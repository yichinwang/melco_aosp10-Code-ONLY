/**
 * @file        ConnectionPolicyManager.java
 * @brief       This file handles Bluetooth connection and pairing.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import android.provider.Settings;
import android.telecom.DisconnectCause;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceListManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IConnectionServiceManagerCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceListCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IPersonalAccountCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IProfileConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PreviousConnectionData;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.TbmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IAvrcpController;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IStartOobPairingCallback;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This class performs all BT connection and pairing related functionality.
 */
public class ConnectionPolicyManager implements
        IDeviceConnectionStatus, IDeviceListCallbacks, IConnectionServiceManagerCallbacks,
        IPersonalAccountCallbacks, IProfileConnectionStatus, ISystemTimeChangeEventListener {

    /**
     * Constant variable used for Initialize String
     */
    private static final String INITIAL_STRING_VALUE = "";

    /**
     * Constant for repeating literal 'mConnectionManager is null'.
     */
    private static final String CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL = "mConnectionManager is null";

    /**
     * Constant for repeating literal 'mDeviceInfotainmentStateManager is null'.
     */
    private static final String CPM_DEVICE_INFOTAINMENT_STATE_MGR_IS_NULL = "mDeviceInfotainmentStateManager is null";

    /**
     * Constant for repeating literal '- Auto Connecting Bt devices'.
     */
    private static final String CONNECTION_POLICY_MANAGER_AUTO_CONNECTING_BT_DEVICES = "- Auto Connecting Bt devices";

    /**
     * Constant for repeating literal 'size : '.
     */

    private static final String CONNECTION_POLICY_MANAGER_SIZE = "size : ";

    /**
     * Constant for repeating literal 'mDeviceListManager is null'.
     */
    private static final String CPM_DEVICE_LIST_MANAGER_IS_NULL = "mDeviceListManager is null";

    /**
     * Constant for repeating literal 'connectionManagerId'.
     */
    private static final String CPM_CONNECTION_MANAGER_ID = "connectionManagerId = [";

    /**
     * Constant for repeating literal 'Current Profile -'.
     */
    private static final String CPM_CURRENT_PROFILE = "Current Profile -";

    /**
     * Constant for repeating literal 'profile case not handled'.
     */
    private static final String CPM_PROFILE_CASE_NOT_HANDLED = "profile case not handled";

    /**
     * Constant for repeating literal 'Device Id -'.
     */
    private static final String CPM_DEVICE_ID = "Device Id -";

    /**
     * Constant for repeating literal 'addConnectA2dpToQueue'.
     */
    private static final String CPM_ADD_CONNECT_A2DP_TO_QUEUE = "addConnectA2dpToQueue";

    /**
     * Constant for repeating literal 'addConnectHfpToQueue'.
     */
    private static final String CPM_ADD_CONNECT_HFP_TO_QUEUE = "addConnectHfpToQueue";

    /**
     * Constant for repeating literal 'Device '.
     */
    private static final String CPM_DEVICE = "Device ";

    /**
     * Constant for repeating literal 'deviceData is null'.
     */
    private static final String CPM_DEVICE_DATA_IS_NULL = "deviceData is null";

    /**
     * Constant for repeating literal 'status - '.
     */
    private static final String CPM_STATUS = "status - ";

    /**
     * Constant for repeating literal 'deviceId - '.
     */
    private static final String CPM_DEVICEID = "deviceId - ";

    /**
     * Constant for repeating literal 'connectionManagerDevId = '.
     */
    private static final String CPM_CM_DEVICEID = "connectionManagerDevId = ";

    /**
     * Constant for repeating literal 'deviceInfo is null'.
     */
    private static final String CPM_DEV_INFO_NULL = "deviceInfo is null";

    /**
     * Constant for repeating literal 'profile = ['.
     */
    private static final String CPM_PROFILE = "profile = [";

    /**
     * Constant for repeating literal 'status = ['.
     */
    private static final String CPM_VAL_STAT = "status = [";

    /**
     * Constant for repeating literal 'deviceId = ['.
     */
    private static final String CPM_DEV_ID_VAL = "deviceId = [";

    /**
     * Constant for repeating literal 'connecting last active = '.
     */
    private static final String CPM_CONN_LAST_ACTIVE = "connecting last active = ";

    /**
     * Constant for repeating literal 'invalid device id'.
     */
    private static final String CPM_INV_DEV_ID = "invalid device id";

    /**
     * Constant for repeating literal '], profileType = ['.
     */
    private static final String CPM_PROFILE_TYPE = "], profileType = [";

    /**
     * Constant for repeating literal 'deviceId null'.
     */
    private static final String CPM_DEV_ID_NULL = "deviceId null";

    /**
     * Constant for repeating literal 'DeviceId : '.
     */
    private static final String CPM_DEV_ID = "DeviceId : ";

    /**
     * Constant for repeating literal 'deviceId is null '.
     */
    private static final String CPM_DEV_ID_IS_NULL = "deviceId is null";

    /**
     * Constant for repeating literal 'deviceData : '.
     */
    private static final String CPM_DEV_DATA = "deviceData : ";

    /**
     * Constant for repeating literal 'Invalid function state'.
     */
    private static final String CPM_INV_FUN_STATE = "Invalid function state";

    /**
     * Constant for repeating literal '], profile = ['.
     */
    private static final String CPM_VAL_PROFILE = "], profile = [";

    /**
     * Constant for repeating literal 'BluetoothDevice null'.
     */
    private static final String CPM_BT_DEV_NULL = "BluetoothDevice null";

    /**
     * Constant for repeating literal 'PairedDeviceListMap :'.
     */
    private static final String CPM_PDL_MAP = "PairedDeviceListMap :";

    /**
     * Constant for repeating literal 'Device Name: '.
     */
    private static final String CPM_DEV_NAME = "Device Name: ";

    /**
     * Constant for repeating literal 'Device Name: '.
     */
    private static final String CPM_UNHANDLED_STATUS = "Unhandled status";

    /**
     * Constant for repeating literal 'checkAndSendConnectingBroadcastToHmi'.
     */
    private static final String CPM_CASCBTH = "checkAndSendConnectingBroadcastToHmi";

    /**
     * Constant for repeating literal 'DeviceData null'.
     */
    private static final String CPM_DIV_DATA_NULL = "DeviceData null";

    /**
     * Constant for repeating literal '], enableStatus = ['.
     */
    private static final String CPM_ENB_STATUS = "], enableStatus = [";

    /**
     * Constant for repeating literal 'enableStatus : '.
     */
    private static final String CPM_ENABLE_STATUS = "enableStatus : ";

    /**
     * Constant for repeating literal ' mDeviceManagerAsyncCallImpl null '.
     */
    private static final String CPM_DMACI_NULL = " mDeviceManagerAsyncCallImpl null ";

    /**
     * Constant for repeating literal 'DevConnMgrService ConnPolicyMgr updateSupportedProfiles '.
     */
    private static final String CPM_DMS_USP = "DevConnMgrService ConnPolicyMgr updateSupportedProfiles ";

    /**
     * Constant for repeating literal 'deviceAddress : '.
     */
    private static final String CPM_DIV_ADDRESS = "deviceAddress : ";

    /**
     * Constant for repeating literal ' connectionType '.
     */
    private static final String CPM_CONN_TYPE = " connectionType ";

    /**
     * Constant for repeating literal 'status: '.
     */
    private static final String CPM_VAL_STATUS = "status: ";

    /**
     * Constant for repeating literal 'mBluetoothDeviceAtCommand is null'.
     */
    private static final String CPM_BTDAC_NULL = "mBluetoothDeviceAtCommand is null";

    /**
     * Constants for repeating log params
     */
    private static final String LOG_PARAM_MAP_ACTIVE_DEVICE = " mapLastActiveDevice=";
    private static final String LOG_PARAM_PROFILE_NAME = " profileName=";
    private static final String LOG_PARAM_DEVICE_ID = " deviceId=";
    private static final String LOG_PARAM_LAST_ACTIVE_CAP = " lastActiveCapability=";
    private static final String LOG_PARAM_CURRENT_CAP = " currentCapability=";
    private static final String LOG_PARAM_DEVICE_DATA = " deviceData=";
    private static final String LOG_NULL_DEVICE = "deviceData is null";
    private static final String LOG_PARAM_DEVICE_INFO = " deviceInfo=";
    private static final String LOG_RESUME_LAST_MODE = "resuming lastmode";

    /**
     * Integer representing true value
     */
    private static final Integer INTEGER_TRUE = 1;

    /**
     * Integer representing false value
     */
    private static final Integer INTEGER_FALSE = 0;

    /**
     * Hash map instance of paired device list
     */
    private static DeviceDataMap sPairedDeviceListMap = new DeviceDataMap();

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Hash map instance of paired device list
     */
    private DeviceDataMap mNotifiedDeviceListMap = new DeviceDataMap();

    /**
     * Bluetooth device for getting bluetooth paired device details.
     */
    private BluetoothDevice mDevice;

    /**
     * Bluetooth Proxy Instance.
     */
    private BluetoothProxy mBluetoothProxy;

    /**
     * Instance of Event Producer
     */
    private EventProducer mEventProducer = null;

    /**
     * StateManager for Projection
     */
    private ProjectionProxy mProjectionProxy;

    /**
     * Saves the Context.
     */
    private Context mContext = null;

    /**
     * Bluetooth name of HU is stored.
     */
    private String mDeviceName;

    /**
     * String to store device id of active phone
     */
    private String mLastNotifiedActivePhone = DeviceServiceConstants.STRING_EMPTY;

    /**
     * Holds the status if pairing is cancelled or not via HU.
     */
    private boolean mStopBtPairing;

    /**
     * Holds the status of bonding in progress.
     */
    private boolean mIsBonding;

    /**
     * Holds the status of discovery mode.
     */
    private boolean mIsDiscoveryModeActive = false;

    /**
     * Holds the status of scan mode in progress.
     */
    private boolean mIsScanMode;

    /**
     * Holds the status of disconnection if CP active when user starts pairing.
     */

    private boolean mIsCpDisconnectionNeeded = false;

    /**
     * Instance of DeviceListManager
     */
    private DeviceListManager mDeviceListManager;

    /**
     * boolean instance to store auto download status
     */
    private boolean mAutoDownload = DeviceConstants.FALSE;

    /**
     * boolean instance to store Ignition Status
     */
    private boolean mIgnitionStatus = DeviceConstants.TRUE;
    /**
     * String to store device id of active phone
     */
    private String mUserSetPhone = DeviceServiceConstants.STRING_EMPTY;

    /**
     * String to store device id of active phone
     */
    private String mLastConnectedPhone = DeviceServiceConstants.STRING_EMPTY;

    /**
     * String to store device id of active phone
     */
    private List<String> mFavoriteDeviceList = new ArrayList<>();

    /**
     * Holds the status of Global DND
     */
    private boolean mGlobalDndStatus;
    /**
     * Instance of QueueHandler to handle all profile connection
     */
    private BtProfileQueueHandler mBtProfileQueueHandler;

    /**
     * Instance of ConnectionManager.
     */
    private ConnectionManager mConnectionManager;


    /**
     * Bluetooth device for sending vendor at commands.
     */
    private BluetoothDevice mBluetoothDeviceAtCommand;

    /**
     * Holds the last pairing status
     */
    private int mLastPairingStatus;
    /**
     * Holds the disconnection count
     */
    private int mDisconnectionCount = DeviceConstants.DEFAULT_INITIALIZE_VALUE;

    /*
     * Holds the device id's of excluded lists
     */
    private CopyOnWriteArrayList<String> mExcludedList = new CopyOnWriteArrayList<>();

    /**
     * Holds the device id's of reconnection List
     */
    private List<String> mReconnectionList = Collections.synchronizedList(new ArrayList<>());

    /**
     * Instance for auto connection timer
     */
    private Timer mAutoConnectionTimer;

    /**
     * Device ID of the last removed device
     */
    private String mLastRemovedDeviceId;

    /**
     * Device ID of the last pair requested device
     */
    private String mLastPairRequestedId;

    /**
     * Variable to check if autoConnectBtDevice need to start
     */
    private boolean mIsAutoConnectBtDeviceNeedToStart = false;

    /**
     * Variable to check if Pairing failure status need to send to hmi
     */
    private boolean mIsPairingFailureRequired = true;

    /**
     * Object to interact with PhoneService
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of Personal Account Manager class
     */
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * Instance to keep previous connection data
     */
    private PreviousConnectionData mPreviousData = null;

    /**
     * Device id of the Current Bonding Device
     */
    private String mCurrentBondingDevice;

    /**
     * Device id of the Current Bonding Device for normal pairing
     */
    private String mCurrentBondingDeviceForNormalPairing = DeviceServiceConstants.CONST_EMPTY;

    /**
     * List to keep device information list
     */
    private List<DeviceInformation> mDeviceInformationList = new ArrayList<>();

    /**
     * Holds the pairing status
     */
    private boolean mIsPairing = false;

    /**
     * Instance to keep previous connection data
     */
    private PreviousConnectionData mPreviousConnectionData = null;

    /*
     * Instance to check is A2dp proxy is obtained or not.
     */
    private boolean mIsA2dpProxyObtained = false;

    /*
     * Instance to check is Hfp proxy is obtained or not.
     */
    private boolean mIsHfpProxyObtained = false;

    /*
     * Instance to check is Pbap proxy is obtained or not.
     */
    private boolean mIsPbapProxyObtained = false;

    /**
     * Variable to keep if device is paired by user itself.
     */
    private boolean mIsAddedDuringPairing = false;

    /**
     * Instance to is check auto connection is needed or not during startup,
     * Sometimes A2dp proxy might not be obtained. So we need to wait until A2dp proxy is obtained
     */
    private boolean mIsAutoConnectNeeded = false;

    /**
     * Instance of {@link DeviceInfotainmentStateManager}
     */
    private DeviceInfotainmentStateManager mDeviceInfotainmentStateManager;

    /**
     * Discovery popup discovery status.
     */
    private int mDiscoveryPopupStatus = DeviceServiceConstants.DISPLAY_STATUS_DISPOSE;

    /**
     * Instance of IDeviceManagerAsyncCallListener
     */
    private IDeviceManagerAsyncCallListener mDeviceManagerAsyncCallImpl;

    /**
     * Used to check whether E call is in progress.
     */
    private boolean mIsECallIsInProgress = false;

    /**
     * Variable to set DM phone bind status
     */
    private boolean mIsDmPhoneBindStatus = false;

    /**
     * Holds the status of UUID in progress.
     */
    private boolean mIsActionUuidReceived;

    /**
     * Variable used to check whether UUIDs info. present for the device
     */
    private boolean mIsUuidsPresent;

    /**
     * Variable used to set previous call status.
     */
    private boolean mIsPreviousCallStatusDialOrHold = false;

    /**
     * Variable used to set HMI screen transition.
     */
    private boolean mIsAnyScreenTransitionHappened = false;

    /**
     * Variable used to set CallData.
     */
    private CallData mPreviousCallData = new CallData();

    /**
     * Map used to store device details for disconnection caused.
     */
    private ArrayList<String> mDisconnectionCauseList = new ArrayList<>();

    /**
     * Map used to store previous call state.
     */
    private ArrayList<Integer> mPreviousCallStateList = new ArrayList<>();

    /**
     * Variable to set maximum devices which can be paired
     */
    private int mMaxDeviceCount = DeviceConstants.CONST_MAX_DEVICE_LIST_COUNT_TWENTY;

    /**
     * String to store current deleted device id
     */
    private String mCurrentDeletedDevice = null;

    /**
     * String to store device id of active phone
     */
    private List<String> mPendingDeletionList = new ArrayList<>();

    /**
     * Variable to check whether WIFI_AA projection request is from MD or not
     */
    private boolean mIsWifiAaProjectionRequestFromMd = false;

    /**
     * Boolean variable to check whether Device list is fecthed from BT Adapter or NOT
     */
    private boolean mDeviceListFetched;

    /**
     * Boolean variable to check whether HFP or A2DP profile auto connection started.
     */
    private boolean mIsHfpOrA2dpAutoconnection = false;

    /**
     * Variable to keep connectionManagerId of the device in which the stop projection request is ongoing due to
     * device delete.
     */
    private int mStopProjectionDeletedDeviceId = DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID;

    /**
     * @brief Constructor performs initialisation and registers intent filter.
     * @param context : Service context.
     */
    public ConnectionPolicyManager(Context context, EventProducer eventProducer) {
        TraceLog.entryLog();
        if (context != null) {
            mContext = context;
            mEventProducer = eventProducer;
            mDeviceListManager = new DeviceListManager(mContext, this);
            mPhoneServiceInterface = new PhoneServiceInterface(context, this);
            mBtProfileQueueHandler = new BtProfileQueueHandler(this);
            mBluetoothProxy = new BluetoothProxy(context, sPairedDeviceListMap,
                    mBtProfileQueueHandler, this, this,
                    this, eventProducer);
            mProjectionProxy = new ProjectionProxy(mContext, eventProducer, sPairedDeviceListMap, this);
            setMaxDeviceCount(DeviceUtility.getMaxPairedDeviceCount(mContext));

            // Register System time change listener
            new SystemTimeChangeEvent(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove the DeviceData from the Device list Map.
     * @param deviceAddress : device address of a device
     */
    private void removeDeviceFromDeviceListMap(String deviceAddress) {
        TraceLog.entryLog();

        if (deviceAddress != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_REMOVE_DEVICE_FROM_LIST_MAP_DEVICE_ADDRESS,
                    deviceAddress);
            sPairedDeviceListMap.remove(deviceAddress);
            this.mBluetoothProxy.removeBluetoothDevice(deviceAddress);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_REMOVE_DEVICE_FROM_LIST_MAP_DEVICE_ADDRESS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Ignition Status
     * @return boolean : Ignition Status
     */
    public boolean isIgnitionStatusOn() {
        TraceLog.entryLog();
        boolean ignitionAndStandByStatus = false;
        if (mIgnitionStatus && mDeviceInfotainmentStateManager != null
                && !mDeviceInfotainmentStateManager.isSystemSleepOrStandby()) {
            ignitionAndStandByStatus = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_IS_IGNITION_STATUS_ON,
                "" + ignitionAndStandByStatus);
        return ignitionAndStandByStatus;
    }

    /**
     * @brief Checks current state of system
     * @return true if current system state is SLEEP/STANDBY
     */
    public boolean isSystemSleepOrStandby() {
        boolean isSystemSleepOrStandby = false;
        if (mDeviceInfotainmentStateManager != null) {
            isSystemSleepOrStandby = mDeviceInfotainmentStateManager.isSystemSleepOrStandby();
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_IS_SYSTEM_SLEEP_STANDBY,
                isSystemSleepOrStandby);
        return isSystemSleepOrStandby;
    }

    /**
     * @brief Method used to set current bonding device
     * @param address : BT address
     */
    @Override
    public void setCurrentBondingDevice(String address) {
        mCurrentBondingDevice = address;
    }

    /**
     * @brief Method used to notify pairing failure status
     * @param status : Status
     * @param deviceData : Instance of DeviceData
     */
    @Override
    public void notifyPairingFailureStatus(int status, DeviceData deviceData) {
        notifyPairingStatus(status, deviceData);
    }

    /**
     * @brief Method used to update PBAP profile status
     * @param connectionStatus : connection status
     * @param deviceId : Device Id
     */
    @Override
    public void updatePbapProfileStatus(int connectionStatus, String deviceId) {
        updateProfileStatus(DeviceConstants.PROFILE_PBAP, connectionStatus, deviceId);
    }

    /**
     * @brief Method to check and clear mIgnitionStatus variable
     * @param ignitionStatus : Current ignition Status
     */
    public void setIgnitionStatus(boolean ignitionStatus) {
        this.mIgnitionStatus = ignitionStatus;
    }

    /**
     * @brief initialize method to start device manger sequence.
     */
    private void initializeDeviceManager() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_INITIALIZE_DEVICE_MANAGER_ENTRY);
        mBluetoothProxy.getEcuSerialNumber();
        enableScanMode(false, true);
        this.mBluetoothProxy.initializeDeviceManager();
        initialisePairedDeviceList();
        getPersonalAccountDeviceData();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Wired info data during eCall.
     * @param deviceInfo : Instance of DeviceInformation.
     */
    @Override
    public void setWiredDeviceInfoEcall(DeviceInformation deviceInfo) {
        this.mBluetoothProxy.setWiredDeviceInfoEcall(deviceInfo);
    }

    /**
     * @brief Method to request projection for a device
     * @param deviceInformation : DeviceData for requesting projection
     */
    @Override
    public void requestProjectionDirectly(DeviceInformation deviceInformation) {
        if (mConnectionManager != null) {
            mConnectionManager.requestProjectionDirectly(deviceInformation);
        }
    }

    /**
     * @brief Method used to turn on location mode.
     */
    @Override
    public void turnOnLocationMode() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_TURN_ON_LOCATION_MODE, "mIgnitionStatus : "
                + mIgnitionStatus);
        //CACDF-146248: Don't set Location Mode ON after getting onAppStop trigger from VPS
        if (mIgnitionStatus) {
            //RACDF-1207: need to enable LOCATION_MODE before starting discovery mode.
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_LOCATION_MODE_ENABLED);
            Settings.Secure.putInt(mContext.getContentResolver(), Settings.Secure.LOCATION_MODE,
                    Settings.Secure.LOCATION_MODE_SENSORS_ONLY);
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_LOCATION_MODE_NOT_ENABLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the HU Name to DB
     * @param huName : HU Device name
     */
    @Override
    public void setHuName(String huName) {
        TraceLog.entryLog();
        mDeviceListManager.setHuName(huName);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the HU Name from DB
     * @return String : HU device name
     */
    @Override
    public String getHuName() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceListManager.getHuName();
    }

    /**
     * @brief Method used to identify auto connection of HFP or A2DP
     * @param isHfpOrA2dpAutoConnection : True if the request is HFP or A2DP auto connection otherwise false
     */
    @Override
    public void setIsHfpOrA2dpAutoConnection(boolean isHfpOrA2dpAutoConnection) {
        mIsHfpOrA2dpAutoconnection = isHfpOrA2dpAutoConnection;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_HFP_OR_A2DP_AUTO_CONNECTION, mIsHfpOrA2dpAutoconnection);
    }

    /**
     * @brief Method to update supporting profiles if any capability changed
     * @param deviceInfo : Instance of DeviceInformation.
     */
    @Override
    public void updateSupportingProfiles(DeviceInformation deviceInfo) {
        mProjectionProxy.updateSupportingProfiles(deviceInfo);
    }

    /**
     * @brief Method to start auto-connection of projection devices
     */
    public void checkUsbConnectionStatusProjection() {
        //To check the USB connection Status
        TraceLog.entryLog();
        //Related to CACDF-18037.

        clearValuesOnStr();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checking usb connection status "
                + "projection");
        if (mDeviceInfotainmentStateManager != null
                && mConnectionManager != null && isIgnitionStatusOn()) {
            // CACSS-12267 For CP device in last mode before getting BT ON status and all proxies
            // need to trigger forcedCapabilityUpdate
            if (getBtOnStatus() && isAllProxiesObtained()) {
                if (LastModeTimer.getInstance().isLastModeTimerExpired()) {
                    mIsAutoConnectBtDeviceNeedToStart = true;
                    LastModeTimer.getInstance().setIsLastModeAlreadyTriggered(true);
                    checkForLastModeConnection();
                    mConnectionManager.processPendingWiredProjection();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_LAST_MODE_TIMER_NOT_EXPIRED);
                }
            } else {
                forceUpdateCapabilityForLastModeCp();
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "mDeviceInfotainmentStateManager is null or last mode is not ready");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_CHECK_USB_CONNECTION_STATUS_DISM_OR_LAST_MODE_NOT_READY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to trigger forceCapabilityUpdate API for CP lastMode
     *        while BT is OFF or proxies not obtained.
     */
    private void forceUpdateCapabilityForLastModeCp() {
        TraceLog.entryLog();
        if (mConnectionManager != null && mPersonalAccountManager != null) {
            if (LastModeTimer.getInstance().isLastModeTimerExpired()
                    && !LastModeTimer.getInstance().isIsLastModeAlreadyTriggered()) {
                Map<String, Object> lastActiveDeviceMap = mPersonalAccountManager.getLastActiveState();
                if (lastActiveDeviceMap != null && !lastActiveDeviceMap.isEmpty()) {
                    int lastActiveProfile = (int) lastActiveDeviceMap.get(DeviceServiceConstants.COLUMN_PROFILE);
                    int lastActiveState = (int) lastActiveDeviceMap.get(
                            DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE);

                    String logParams = LOG_PARAM_MAP_ACTIVE_DEVICE + lastActiveDeviceMap.toString();
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_MAP_ACTIVE_DEVICE, logParams);

                    // Checks whether CP device last active device and profile is currently available
                    // to trigger forceCapabilityUpdate
                    if (lastActiveProfile == DeviceConstants.PROFILE_CAR_PLAY
                            && lastActiveState == DeviceConstants.ConnectionState.CONNECTED) {
                        int connectionManagerDevId = (int) lastActiveDeviceMap.get(
                                DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID);
                        // String deviceId can be null since it does not have functional usage
                        mConnectionManager.requestForceCapabilitiesUpdate(null, connectionManagerDevId, true);
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "profile don't support car play or wasn't the last connected device");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_LAST_MODE_NOT_READY);
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "lastActiveDeviceMap is null or empty");
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CPM_CHECK_USB_CONNECTION_STATUS_LAST_ACTIVE_DEVICE_MAP_NULL_OR_EMPTY);
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_LAST_MODE_TIMER_NOT_EXPIRED);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mPersonalAccountManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_PAM_NULL,
                    "mPersonalAccountManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear variables on STR.
     */
    private void clearValuesOnStr() {
        mIsAutoConnectBtDeviceNeedToStart = false;
        mIsAutoConnectNeeded = true;
        this.mBluetoothProxy.clearLastDisconnectionData();
        this.mBluetoothProxy.clearConnectionProgress();
        this.mBluetoothProxy.stopAutoConnection();
        clearExcludedList();
    }

    /**
     * @brief Method used to check for last mode connection.
     */
    private void checkForLastModeConnection() {
        TraceLog.entryLog();
        if (mConnectionManager != null && isIgnitionStatusOn() && getBtOnStatus() && isAllProxiesObtained()) {
            mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
            List<DeviceInformation> deviceInformationList = mConnectionManager
                    .getDevicesByQuery(new DeviceQuery().isConnected(Constants.ConnectionMethodKey.CONN_USB));
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceInformationList = ["
                    + deviceInformationList + "]");
            mDeviceInformationList.clear();
            if (deviceInformationList != null && !deviceInformationList.isEmpty()) {
                for (DeviceInformation devInfo : deviceInformationList) {
                    Set<String> capabilities = devInfo.getCapabilities();
                    if ((capabilities != null) && (capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                            || capabilities.contains(DeviceServiceConstants.Capability.CARLIFE)
                            || capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                            || capabilities.contains(DeviceServiceConstants.Capability
                            .WIFI_ANDROIDAUTO) || capabilities.contains(DeviceServiceConstants
                            .Capability.WIFI_CARLIFE) || capabilities
                            .contains(DeviceServiceConstants.Capability.WIFI_CARPLAY) || capabilities
                            .contains(DeviceServiceConstants.Capability.IPOD) || capabilities
                            .contains(DeviceServiceConstants.Capability.MTP))) {

                        mDeviceInformationList.add(devInfo);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                            .CPM_CHK_LST_MODE_CAPABILITIES, "capabilities:"
                                    + capabilities + " " + mDeviceInformationList.size());
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "checkForLastModeConnection cap:" + capabilities);
                    }
                }
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceInformationList = ["
                    + mDeviceInformationList + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHECK_USB_CONNECTION_STATUS_PROJECTION_DEVICE_INFO_LIST,
                    mDeviceInformationList.size());
            checkLastProjectionActive();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "checkForLastModeConnection "
                    + "mConnectionManager null or bt on status false");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_CHK_LAST_MODE_CONN_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Clears auto connection requests and other connection requests from queue
     */
    public void clearQueueForWiredProjection() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "clearing queue");
        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
        this.mBluetoothProxy.removeAllDevicesConnectedStatusFromProfileMap();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether projection is top screen or not
     * @return : true if projection is currently shown
     */
    public boolean isProjectionScreenOnTop() {
        return mProjectionProxy.isProjectionScreenOnTop();
    }

    /**
     * @brief Method to get Status of all proxies
     * @return boolean : proxi status
     */
    private boolean isAllProxiesObtained() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "mIsHfpProxyObtained = [" + mIsHfpProxyObtained
                        + "], mIsA2dpProxyObtained = [" + mIsA2dpProxyObtained
                        + "], mIsPbapProxyObtained = [" + mIsPbapProxyObtained + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_ALL_PROXY_OBTND_VALUE,
                new Integer[]{mIsHfpProxyObtained ? 1 : 0, mIsA2dpProxyObtained ? 1 : 0, mIsPbapProxyObtained ? 1 : 0});
        return mIsA2dpProxyObtained && mIsHfpProxyObtained && mIsPbapProxyObtained;
    }

    /**
     * @brief Method to request Projection for the  FirstDevice in mDeviceInformationList
     */
    private void requestProjectionFirstDevice() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "requestProjectionFirstDevice");
        if (mConnectionManager != null && !mDeviceInformationList.isEmpty()) {
            DeviceInformation deviceInformation = mDeviceInformationList
                    .get(DeviceServiceConstants.ARRAY_FIRST_INDEX);
            if (deviceInformation != null) {
                int connectionManagerId = deviceInformation.getId();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection first device: connectionManagerId = ["
                        + connectionManagerId + "], deviceName = [" + deviceInformation.getName() + "]");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_DEVICE_CONNECTION_MANAGER_ID,
                        "connectionManagerId=[" + connectionManagerId + "]Name:" + deviceInformation.getName());
                int portNumber = mConnectionManager.getDevicePortNumber(connectionManagerId);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "portNumber = "
                        + portNumber);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_PORT_NUMBER, portNumber);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "changedDeviceStatus called from"
                        + " DeviceManagerService");
                mConnectionManager.changedDeviceStatus(connectionManagerId, 1, deviceInformation);
                DeviceData deviceData = getDeviceDataFromDevId(connectionManagerId);
                if (deviceData != null) {
                    Map<Integer, Boolean> profileEnableStatus = mDeviceListManager
                            .getProfileEnableStatus(deviceData.getDeviceId());
                    if (profileEnableStatus != null
                            && (!profileEnableStatus.get(DeviceConstants.PROFILE_ANDROID_AUTO)
                            || !profileEnableStatus.get(DeviceConstants.PROFILE_CAR_PLAY))) {
                        autoConnectRequestStartup();
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_AUTO_CONNECT_BT_DEVICES,
                                connectionManagerId);
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "Either CarPlay or AA " + "- Not starting Connecting Bt devices");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MGR_REQUEST_PROJECTION_FIRST_NO_PROJECTION_PROFILE_ENABLE,
                                "Either CP or AA - Not starting Connecting Bt devices");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            "deviceData is null " + CONNECTION_POLICY_MANAGER_AUTO_CONNECTING_BT_DEVICES);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_DEVICE_DATA_IS_NULL,
                            "DeviceData is null, Auto connecting BT devices");
                    autoConnectRequestStartup();
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "deviceInformation is null " + CONNECTION_POLICY_MANAGER_AUTO_CONNECTING_BT_DEVICES);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_DEVICE_INFO_IS_NULL,
                        "deviceInformation is null, Auto Connecting Bt devices");
                autoConnectRequestStartup();
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "mConnectionManager is null or mDeviceInformationList is empty "
                            + CONNECTION_POLICY_MANAGER_AUTO_CONNECTING_BT_DEVICES);
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_CONNECTION_MANAGER_OR_INFO_IS_NULL,
                    "mConnectionManager is null or mDeviceInfo is empty Auto Connecting Bt devices");
            autoConnectRequestStartup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to retrieve stored devices data from Personal Account DB.
     */
    private void getPersonalAccountDeviceData() {
        TraceLog.entryLog();
        try {
            if (mPersonalAccountManager != null) {
                List<String> favoriteList  = mPersonalAccountManager.getPersonalAccountDeviceData();
                validatePersonalAccountData(favoriteList);
            }
            TraceLog.exitLog();
        } catch (JSONException jsonExceptionObj) {
            TraceLog.exceptionLog("jsonExceptionObj : ", jsonExceptionObj);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_GET_PERSONAL_ACCOUNT_DEVICE_DATA_EXCEPTION,
                    jsonExceptionObj.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get remove bond status.
     * @param deviceId : Device id.
     * @param status : Status for remove bond.
     */
    @Override
    public void removeBondStatus(@NonNull String deviceId, boolean status) {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "removeBondStatus deleteDevice status :"
                + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_REMOVE_BOND_STATUS, status);
        if (!status) {
            if (this.mBluetoothProxy.checkDeviceInAndroidFw(deviceId)) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device is present in Android FW");
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_REMOVE_BOND_STATUS_DEVICE_IN_ANDROID_FW);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device is not present "
                        + "in Android FW,deleting");
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_REMOVE_BOND_STATUS_DEVICE_NOT_IN_ANDROID_FW);
                deleteDeviceAndNotify(deviceId, false);
            }
        } else {
            //CACDF-72519 : Fix for unwanted auto-connection for the removed device.
            removeDeviceFromAutoConnectionProcess(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to remove the device from auto-connection process.
     * @param deviceId : Removed device id.
     */
    private void removeDeviceFromAutoConnectionProcess(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "removeDeviceFromAutoConnectionProcess dev:: " + deviceId);
        addToExcludedList(deviceId, DeviceConstants.ConnectionState.DISCONNECTED);
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "removeDeviceFromAutoConnectionProcess devData:: " + deviceData
                            .toString());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CPM_RMV_DEV_FRM_AUTO_CNCTN_DATA, deviceData.toString());
            int devId = deviceData.getConnectionManagerDevId();
            mBtProfileQueueHandler.removeDevicesFromMap(deviceId, devId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "removeDeviceFromAutoConnectionProcess devData null !!!");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_RMV_DEV_FRM_AUTO_CNCTN_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to validate personal account stored favorite data with
     *        available pair list.
     * @param favoriteList : List to hold favorite data
     */
    private void validatePersonalAccountData(List<String> favoriteList) {
        TraceLog.entryLog();
        //The method call done to delete entire favorite table.(Delete Previous user favorite data).
        if (mDeviceListManager.deleteDeviceFavoriteData()) {
            if (favoriteList != null) {
                if (favoriteList.isEmpty()) {
                    setPersonalAccountDeviceData(favoriteList);
                    mDeviceListManager.updateDeviceListSort();
                } else {
                    if (!sPairedDeviceListMap.isEmpty()) {
                        validateFavoriteData(favoriteList);
                    } else {
                        favoriteList.clear();
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONNECTION_POLICY_MANAGER_SIZE
                                + favoriteList.size());
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_DEVICE_FAVOURITE_LIST_SIZE,
                                favoriteList.size(), CONNECTION_POLICY_MANAGER_SIZE + favoriteList.size());
                        setPersonalAccountDeviceData(favoriteList);
                        mDeviceListManager.updateDeviceListSort();
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "favoriteList is null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_DEVICE_FAVOURITE_LIST_NULL,
                        "ListNull", "favoriteList is null");
                mDeviceListManager.updateDeviceListSort();
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "previous profile favorite Deletion Failed");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_DEVICE_FAVOURITE_LIST_DELETION,
                    "DeletionFailed", "previous profile favorite Deletion Failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to validate favorite data with available pair list.
     * @param favoriteList : List to hold favorite data
     */
    private void validateFavoriteData(List<String> favoriteList) {
        TraceLog.entryLog();

        for (String str : new ArrayList<>(favoriteList)) {
            if (!sPairedDeviceListMap.containsKey(str)) {
                favoriteList.remove(str);
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONNECTION_POLICY_MANAGER_SIZE
                + favoriteList.size());
        if (!favoriteList.isEmpty()) {
            sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_VALIDATE_FAVOURITE_DATA_FAVOURITE_LIST_SIZE,
                favoriteList.size());
            for (String str : favoriteList) {
                mDeviceListManager.insertPersonalActFavData(str);
            }
        } else {
            setPersonalAccountDeviceData(favoriteList);
        }
        mDeviceListManager.updateDeviceListSort();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update current favorite data in to personal account DB.
     * @param favoriteList : List which holds the current favorite data
     */
    private void setPersonalAccountDeviceData(List<String> favoriteList) {
        TraceLog.entryLog();
        try {
            if (mPersonalAccountManager != null) {
                mPersonalAccountManager.setPersonalAccountDeviceData(favoriteList);
            }
        } catch (JSONException jsonException) {
            TraceLog.exceptionLog("JSONException : ", jsonException);
            sLogUtility.error(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DEVICE_ON_SERVICE_JSON_EXCEPTION,
                    jsonException.toString());
        }
        TraceLog.exitLog();
    }

    /**
     *@brief Method used to insert the Disconnection count into the table
     *       CACDF-7494 function called from onAppStart
     */
    public void insertDisconnectionsCountTable() {
        TraceLog.entryLog();
        if (mDeviceListManager != null) {
            int ignitionId = mDeviceListManager.getMaxIgnitionId();
            //CACDF-7494 Increament Ignition ID
            ignitionId++;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "ignitionId : " + ignitionId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "mDisconnectionCount : " + mDisconnectionCount);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DEVICE_IGNITION_ID,
                    new Integer[]{ignitionId, mDisconnectionCount});

            // BT12-4-6 Bluetooth Disconnections Counter: during current Ignition: Max count is FF(255)
            int disconnectionCount = mDisconnectionCount;
            if (disconnectionCount > DeviceServiceConstants.DEVICE_MAX_DISCONNECT_COUNT) {
                disconnectionCount = DeviceServiceConstants.DEVICE_MAX_DISCONNECT_COUNT;
            } else {
                // Do Nothing
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Final disconnectionCount : " + disconnectionCount
                            + " ignitionId : " + ignitionId);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_DEVICE_DISCONNECTION_COUNT_FINAL,
                    new Integer[]{ignitionId, disconnectionCount});
            mDeviceListManager.addDisconnectionCount(ignitionId, disconnectionCount);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_LIST_MANAGER_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_INSERT_DISCONNECTION_DEVICE_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize ConnectionManager.
     */
    public void initializeOnExtServiceConnection(DeviceManagerServiceImpl dmsInterfaceImpl) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "initializeOnExtServiceConnection");
        mConnectionManager = new ConnectionManager(mContext, this, dmsInterfaceImpl);

        mPersonalAccountManager = new PersonalAccountManager(this, mContext);
        mDeviceInfotainmentStateManager = new DeviceInfotainmentStateManager(mContext, this);
        //fix for CACDF-54186 - TBM Initialization and binding.
        TbmServiceManager tbmServiceManager = new TbmServiceManager(mContext, this);
        tbmServiceManager.bindTbmService();
        mPhoneServiceInterface.bindService();
        this.mBluetoothProxy.setConnectionManager(mConnectionManager);
        mProjectionProxy.initialize(mConnectionManager);
        // Enable bluetooth if bluetooth is disabled.
        if (this.mBluetoothProxy.isBtOnInFw()) {
            initializeDeviceManager();
            checkUsbConnectionStatusProjection();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "mBluetoothAdapter is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_INITIALIZE_ON_EXT_SERVICE_BT_ADAPTER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if any projection was active before last shutdown or not
     */
    private void checkLastProjectionActive() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checking last active projection");
        //To check if any projection was active before last shutdown or not
        Map<String, Object> mapLastActiveDevice = null;
        if (mPersonalAccountManager != null) {
            mapLastActiveDevice = mPersonalAccountManager.getLastActiveState();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mPersonalAccountManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHECK_LAST_PROJECTION_ACTIVE_PERSONAL_ACCOUNT_MANAGER,
                    "mPersonalAccountManager is null");
        }
        //Checking this device is connected before last ignition off
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mapLastActiveDevice = " + mapLastActiveDevice);
        if (mConnectionManager != null) {
            if (mapLastActiveDevice != null && !mapLastActiveDevice.isEmpty()) {
                int lastActiveProfile = (int) mapLastActiveDevice.get(DeviceServiceConstants.COLUMN_PROFILE);
                String logParams = LOG_PARAM_MAP_ACTIVE_DEVICE + mapLastActiveDevice.toString();
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_LAST_PROJECTION_ACTIVE, logParams);
                // CACDF-119678: Check for projection support in device in DM's DB
                if (isAnyProjectionActive(mapLastActiveDevice) && isProfileSupported(mapLastActiveDevice)) {
                    //Active
                    int connectionManagerDevId = (int) mapLastActiveDevice.get(
                            DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID);
                    String lastActiveCapability = (String) mapLastActiveDevice.get(
                            DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY);
                    String profileName = DeviceUtility.getProfileTypeId(lastActiveProfile);
                    logParams = LOG_PARAM_PROFILE_NAME + profileName + LOG_PARAM_DEVICE_ID + connectionManagerDevId
                            + LOG_PARAM_LAST_ACTIVE_CAP + lastActiveCapability;
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_CHECK_LAST_PROJECTION_ACTIVE_PROFILE_NAME, logParams);
                    if (mDeviceInfotainmentStateManager != null) {
                        if (mDeviceInfotainmentStateManager.isSystemSleepOrStandby()) {
                            // Projection requests blocked while system in SLEEP/STANDBY state.
                            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJECTION_BLOCKED_IN_SYSTEM_SLEEP);
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection request blocked while "
                                    + "system in SLEEP/STANDBY state");
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONNECTION_MANAGER_ID
                                    + connectionManagerDevId + "]");
                        } else {
                            // Projection requests handled while system not in SLEEP/STANDBY state.
                            if (getDeviceDataFromDevId(connectionManagerDevId) != null) {
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_CHECK_LAST_PROJECTION_ACTIVE_DEVICE_FOUND_IN_DM_DB);
                                if (!getDeviceDataFromDevId(connectionManagerDevId).getChargeOnlyMode()
                                        && mConnectionManager.getDeviceInfo(connectionManagerDevId) != null) {
                                    //CACDF-113895 : Block lastMode, while TBM call is in progress
                                    if (!getIsECallInProgress()) {
                                        addConnectionRequestToQueue(String.valueOf(connectionManagerDevId),
                                                profileName,
                                                DeviceConstants.ConnectionState.CONNECTED, false,
                                                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                                                false, true,
                                                lastActiveCapability); //Last mode request will be true only from here.
                                    } else {
                                        mBluetoothProxy.storeTbmProjectionDetails(
                                                connectionManagerDevId, lastActiveProfile);
                                    }
                                } else {
                                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Charge only mode is ON "
                                            + "or device not found in CMS");
                                    sLogUtility.info(DeviceManagerServiceLogIds
                                            .CPM_CHECK_LAST_PROJECTION_ACTIVE_CHARGE_ONLY_OR_DEVICE_NOT_IN_CMS);
                                    autoConnectRequestStartup();
                                }
                            } else {
                                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "getDeviceDataFromDevId is null");
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_CHECK_LAST_PROJECTION_ACTIVE_DEVICE_NOT_FOUND_IN_DM_DB);
                                //CACDF-113895 : Block lastMode, while TBM call is in progress
                                if (!getIsECallInProgress()) {
                                    addConnectionRequestToQueue(String.valueOf(connectionManagerDevId),
                                            profileName,
                                            DeviceConstants.ConnectionState.CONNECTED, false,
                                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                                            false, true,
                                            lastActiveCapability); //Last mode request will be true only from here.
                                } else {
                                    mBluetoothProxy.storeTbmProjectionDetails(
                                            connectionManagerDevId, lastActiveProfile);
                                }
                            }

                        }
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_INFOTAINMENT_STATE_MGR_IS_NULL);
                    }
                } else {
                    //Not Active
                    requestProjectionFirstDevice();
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHECK_LAST_PROJECTION_ACTIVE_PROJECTION_NOT_FOUND);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mapLastActiveDevice is null or empty");
                // CACDF-58651 : Projection should be requested for first device, if last active
                // mode is empty.
                requestProjectionFirstDevice();
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
    }

    /**
     * @brief Checks whether last active device and profile is currently available
     * @param mapLastActiveDevice : Instance of last active device
     * @return boolean : true if last active device is available
     */
    private boolean isProfileSupported(Map<String, Object> mapLastActiveDevice) {
        boolean isProfileSupported = false;
        if (mapLastActiveDevice != null) {
            int profile = (int) mapLastActiveDevice.get(DeviceServiceConstants.COLUMN_PROFILE);
            int deviceId = (int) mapLastActiveDevice.get(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID);
            DeviceData deviceData = getDeviceDataFromDevId(deviceId);
            if (deviceData != null) {
                isProfileSupported = deviceData.getProfileMap().containsKey(profile);
            } else {
                // deviceId is not available. return false
            }
        } else {
            // last active map is null. return false
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_PROFILE_SUPPORTED, isProfileSupported);
        return isProfileSupported;
    }

    /**
     * @brief : Method to get current capability
     * @param connectionManagerDevId : Connection manager Dev Id
     * @param lastActiveCapability : Last active capability of the device
     * @return String :  current active capability of the device
     */
    private String getCurrentCapability(int connectionManagerDevId, String lastActiveCapability) {
        TraceLog.entryLog();
        String currentCapability = DeviceInformation.DeviceCapability.CAP_INVALID;
        if (lastActiveCapability != null && mConnectionManager != null) {
            DeviceInformation deviceInformation = mConnectionManager.getDeviceInfo(connectionManagerDevId);
            if (deviceInformation != null && deviceInformation.getCapabilities() != null
                    && !deviceInformation.getCapabilities().isEmpty()) {

                Set<String> capabilitySet = deviceInformation.getCapabilities();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " deviceId = " + connectionManagerDevId
                        + " CapabilitySet = " + capabilitySet.toString());
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CURRENT_CAPABILITY_SET,
                        capabilitySet.toString());

                currentCapability = mConnectionManager.decideCurrentCapability(capabilitySet);
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CURRENT_CAPABILITY, currentCapability);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " deviceId = " + connectionManagerDevId
                + " currentCapability = " + currentCapability);
        TraceLog.exitLog();
        return currentCapability;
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
        this.mBluetoothProxy.addConnectionRequestToQueue(deviceId, profileName,
                finalStatus, isProjectionAutoConnection, connectionRequestType, isUserRequested,
                isLastModeRequest, lastActiveCapability);
    }

    /**
     * @brief : Method to check if Device Present In Usb List
     * @param connectionManagerDevId : Connection manager Dev Id
     * @return true if present else false.
     */
    private boolean checkDevicePresentInUsbList(int connectionManagerDevId) {
        boolean isPresent = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkDevicePresentInUsbList id"
                + connectionManagerDevId);
        for (DeviceInformation deviceInformation : mDeviceInformationList) {
            if (deviceInformation.getId() == connectionManagerDevId) {
                isPresent = true;
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_IS_IN_USB_LIST, isPresent);
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "checkDevicePresentInUsbList status"
                + isPresent);
        return isPresent;
    }

    /**
     * @brief This method will autoconnect previosly connected device during ignition off
     */
    private void autoConnectBtDevices() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_AUTO_CONNECT_BT_DEVICES_IS_AUTO_CONNECTION_NEEDED,
                mIsAutoConnectBtDeviceNeedToStart);
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "is autoconnection need to start-"
                + mIsAutoConnectBtDeviceNeedToStart);

        do {
            if (mIsAutoConnectBtDeviceNeedToStart
                    && mConnectionManager != null && !mConnectionManager.isAnyProjectionRequestOngoing()) {
                mReconnectionList = Collections.synchronizedList(new ArrayList<>(getSortedDeviceList()));
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_AUTO_CONNECT_BT_DEVICES_RECONNECTION_LIST_SIZE,
                        mReconnectionList.size());

                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_AUTO_CONNECT_BT_DEVICES_EXCLUDED_LIST, mExcludedList
                        .toString());
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_AUTO_CONNECT_BT_DEVICES_UNWANTED_AUTO_CONNECTION);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "unwanted auto connection");
                break;
            }
            List<String> reconnectionList = new ArrayList<>(mReconnectionList);
            for (String deviceId : reconnectionList) {
                //Exclude autoconnecting of devices that is in mExcludedList
                if (mExcludedList.contains(deviceId)) {
                    continue;
                }
                DeviceData deviceData = getDeviceData(deviceId);
                if (deviceData == null) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "autoConnectDevices: device data is null");
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_AUTO_CONNECT_DEVICE_DEVICE_DATA_NULL);
                    continue;
                }
                List<Integer> connectedProfiles = mDeviceListManager
                        .getSupportedProfiles(deviceId);
                TraceLog.log(DeviceServiceConstants.TAG, "connectedProfiles -"
                        + connectedProfiles);
                TraceLog.log(DeviceServiceConstants.TAG, "isAnyHfpConnected -"
                        + isAnyHfpConnected() + " isMaximumBtsaConnected - "
                        + isMaximumBtsaConnected() + " isAnyProjectionActive - "
                        + isAnyProjectionActive());

                Boolean isOtherHfpConnected = this.mBluetoothProxy.isOtherHfpConnected(deviceData.getDeviceId());

                //if TBM call is in progress ,then auto connection should be blocked.
                boolean isECallInProgress = getIsECallInProgress();
                if (!isECallInProgress) {

                    // Fix for CACDF-70913
                    // Update autoconnection variable to true, when started
                    this.mBluetoothProxy.setAutoConnection(true);

                    if (!isAnyProjectionActive()) {
                        if (mConnectionManager != null
                                && !mConnectionManager.isAnyProjectionRequestOngoing()) {
                            for (int profile : connectedProfiles) {
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "getLastActiveProjectionDevice Device "
                                            + mProjectionProxy.getLastActiveProjectionDevice()
                                            + "deviceData.getConnectionManagerDevId():"
                                            + deviceData.getConnectionManagerDevId());
                                sLogUtility.info(DeviceManagerServiceLogIds
                                    .CPM_GET_LAST_ACTIVE_PRJECTION, mProjectionProxy
                                    .getLastActiveProjectionDevice());

                                // Normal autoconnection scenario
                                if (mProjectionProxy.getLastActiveProjectionDevice()
                                    == DeviceServiceConstants.INDEX_MINUS_TWO
                                    || mProjectionProxy.getLastActiveProjectionDevice()
                                    == DeviceServiceConstants.INDEX_MINUS_ONE) {

                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                        "Auto-connectBtDevices called");
                                    TraceLog.log(DeviceServiceConstants.TAG, CPM_CURRENT_PROFILE
                                        + profile);
                                    switch (profile) {
                                        case DeviceConstants.PROFILE_HFP:
                                            autoConnectHfpProfile(deviceId, deviceData, profile);
                                            break;
                                        case DeviceConstants.PROFILE_A2DP:
                                            autoConnectA2dpProfile(deviceId, deviceData, profile);
                                            break;
                                        case DeviceConstants.PROFILE_ANDROID_AUTO:
                                            autoConnectAndroidAuto(deviceData, isOtherHfpConnected, profile);
                                            break;
                                        case DeviceConstants.PROFILE_CAR_PLAY:
                                            autoConnectCarplay(deviceData, profile);
                                            break;
                                        default:
                                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                                CPM_PROFILE_CASE_NOT_HANDLED);
                                            break;
                                    }
                                } else {
                                    // autoconnection scenario if last projection active device present
                                    TraceLog.log(DeviceServiceConstants.TAG, CPM_CURRENT_PROFILE
                                        + profile);
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                        "Auto-connectBtDevices called if last projection active device present");
                                    switch (profile) {
                                        case DeviceConstants.PROFILE_ANDROID_AUTO:
                                            autoConnectAndroidAuto(deviceData, isOtherHfpConnected, profile);
                                            break;
                                        case DeviceConstants.PROFILE_CAR_PLAY:
                                            autoConnectCarplay(deviceData, profile);
                                            break;
                                        default:
                                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                                CPM_PROFILE_CASE_NOT_HANDLED);
                                            break;
                                    }
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "Projection request ongoing");
                        }

                    } else {
                        if (getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_LIFE) {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "startAutoConnectionForBt profiles called");
                            sLogUtility.info(DeviceManagerServiceLogIds.CPM_START_AUTO_CONNECTION_FOR_BT);
                            //CACAQ-9685 - Autoconnection of other profiles during CL connection
                            if (!(isMaximumHfpConnected() && isMaximumBtsaConnected())
                                && !mIsScanMode && !mIsBonding && !mIsPairing) {
                                for (int profile : connectedProfiles) {
                                    TraceLog.log(DeviceServiceConstants.TAG, CPM_CURRENT_PROFILE
                                        + profile);
                                    switch (profile) {
                                        case DeviceConstants.PROFILE_HFP:
                                            handleAutoConnectionForHfpProfile(deviceId, deviceData,
                                                    profile);
                                            break;

                                        case DeviceConstants.PROFILE_A2DP:
                                            if (!isProjectionActive(deviceId)
                                                    && !isProjectionRequestOngoingForDevice(deviceId)) {
                                                handleAutoConnectionForA2dpProfile(deviceId,
                                                        deviceData, DeviceConstants.PROFILE_A2DP);
                                            }
                                            break;

                                        default:
                                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                                    CPM_PROFILE_CASE_NOT_HANDLED);
                                            break;
                                    }
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "startAutoConnectionForBtsa called");
                            sLogUtility.info(DeviceManagerServiceLogIds.CPM_START_AUTO_CONNECTION_FOR_BTSA);
                            if (!isMaximumBtsaConnected() && connectedProfiles.contains(
                                DeviceConstants.PROFILE_A2DP) && !isProjectionActive(deviceId)
                                && !isProjectionRequestOngoingForDevice(deviceId)
                                    //CACDF-102556 : Fix for BTSA connection when 2.4Ghz CP active
                                    && !isWirelessCpWifeModeSupportedDeviceActive()) {
                                handleAutoConnectionForA2dpProfile(deviceId, deviceData,
                                    DeviceConstants.PROFILE_A2DP);
                            }
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                            "E-call is in progress");
                }
            }
        } while (false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to auto-connect carplay devices
     * @param deviceData : Instance of DeviceData
     * @param profile : profile.
     */
    private void autoConnectCarplay(DeviceData deviceData, int profile) {
        if (deviceData != null && deviceData.getProfileMap() != null) {
            int status = deviceData.getProfileMap().get(DeviceConstants.PROFILE_CAR_PLAY);
            if (status != BluetoothProfile.STATE_CONNECTED && !isAnyHfpConnected() && !isAnyProjectionActive()) {
                TraceLog.log(DeviceServiceConstants.TAG,
                        "AutoConnecting Carplay");
                boolean enableStatus = deviceData.getProfileEnableStatus().get(profile);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_AUTO_CONNECT_CP,
                        enableStatus);
                if (enableStatus && !deviceData.getChargeOnlyMode()
                        && (deviceData.getConnectionManagerDevId()
                        == mProjectionProxy.getLastActiveProjectionDevice()
                        || mProjectionProxy.getLastActiveProjectionDevice() == DeviceServiceConstants
                        .INDEX_MINUS_TWO)) {
                    mProjectionProxy.addStartCarPlayToQueue(deviceData.getDeviceId());
                }
            }
        }
    }

    /**
     * @brief Method used to auto-connect AA devices
     * @param deviceData : instance of deviceData
     * @param isOtherHfpConnected : status for other HF connection
     * @param profile : Profile
     */
    private void autoConnectAndroidAuto(DeviceData deviceData, Boolean isOtherHfpConnected, int profile) {
        if (deviceData != null && deviceData.getProfileMap() != null) {
            int status = deviceData.getProfileMap().get(DeviceConstants.PROFILE_ANDROID_AUTO);
            if (status != BluetoothProfile.STATE_CONNECTED && !isOtherHfpConnected && !isAnyProjectionActive()) {
                TraceLog.log(DeviceServiceConstants.TAG,
                        "AutoConnecting Android Auto");
                if (deviceData.getProfileEnableStatus().get(profile)
                        && !deviceData.getChargeOnlyMode() && (deviceData
                        .getConnectionManagerDevId()
                        == mProjectionProxy.getLastActiveProjectionDevice()
                        || mProjectionProxy.getLastActiveProjectionDevice() == DeviceServiceConstants
                        .INDEX_MINUS_TWO)) {
                    mProjectionProxy.addStartAndroidAutoToQueue(deviceData
                            .getDeviceId());
                }
            }
        }
    }

    /**
     * @brief Method used to auto-connect A2dp profile
     * @param deviceId : Device Id
     * @param deviceData : Instance of deviceData
     * @param profile : Profile
     */
    private void autoConnectA2dpProfile(String deviceId, DeviceData deviceData, int profile) {
        TraceLog.entryLog();
        if (deviceData != null) {
            // Connect A2dp profile if projection is not active and maximum btsa not connected
            if (!isMaximumBtsaConnected() && !isAnyProjectionActive()) {
                handleAutoConnectionForA2dpProfile(deviceId, deviceData, profile);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to handle A2DP auto-connection
     * @param deviceId : Device id
     * @param deviceData : Device Data
     * @param profile : A2DP profile.
     */
    private void handleAutoConnectionForA2dpProfile(String deviceId, @NonNull DeviceData deviceData,
                                                    int profile) {
        TraceLog.entryLog();
        int status = deviceData.getProfileMap().get(DeviceConstants.PROFILE_A2DP);
        if (status != DeviceConstants.ConnectionState.CONNECTED
                && deviceData.getProfileEnableStatus().get(profile) && !deviceData.getChargeOnlyMode()) {
            this.mBluetoothProxy.addConnectA2dpToQueue(deviceId, false);
            this.mBluetoothProxy.addConnectAvrcpToQueue(deviceId, false);
            TraceLog.log(DeviceServiceConstants.TAG, CPM_DEVICE_ID + deviceId + CPM_ADD_CONNECT_A2DP_TO_QUEUE);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_AUTO_CONNECT_A2DP_PROFILE,
                    deviceId, CPM_DEVICE_ID + deviceId + CPM_ADD_CONNECT_A2DP_TO_QUEUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to auto-connect HFP profile
     * @param deviceId : device id
     * @param deviceData : DeviceData
     * @param profile : profile
     */
    private void autoConnectHfpProfile(String deviceId, DeviceData deviceData, int profile) {
        TraceLog.entryLog();
        if (!isMaximumHfpConnected() && !isAnyProjectionActive()) {
            handleAutoConnectionForHfpProfile(deviceId, deviceData, profile);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to auto-connect HFP profiles
     * @param deviceId : DeviceId
     * @param deviceData : DeviceData
     * @param profile : Profile for the same.
     */
    private void handleAutoConnectionForHfpProfile(String deviceId, @NonNull DeviceData deviceData,
                                                   int profile) {
        TraceLog.entryLog();
        int status = deviceData.getProfileMap().get(DeviceConstants.PROFILE_HFP);
        if (status != DeviceConstants.ConnectionState.CONNECTED
                && deviceData.getProfileEnableStatus().get(profile) && !deviceData.getChargeOnlyMode()) {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CPM_AUTO_CONNECT_HFP_PROFILE, deviceId, CPM_DEVICE_ID
                    + deviceId + CPM_ADD_CONNECT_HFP_TO_QUEUE);
            TraceLog.log(DeviceServiceConstants.TAG, CPM_DEVICE + "Id -" + deviceId
                    + CPM_ADD_CONNECT_HFP_TO_QUEUE);
            this.mBluetoothProxy.addConnectHfpToQueue(deviceId, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the bonded device list into the sPairedDeviceListMap.
     */
    private void initialisePairedDeviceList() {
        TraceLog.entryLog();
        ArrayList<String> allDeviceList = new ArrayList<>();
        Set<BluetoothDevice> bluetoothDeviceSet = this.mBluetoothProxy.getBondedDevices();
        if (bluetoothDeviceSet != null && this.mBluetoothProxy.isBtOnInFw()) {
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_INITIALIZE_PAIRED_DEVICE_LIST_BONDED_DEVICES_SIZE,
                    bluetoothDeviceSet.size());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CPM_INITIALIZE_PAIRED_DEVICE_LIST_BONDED_DEVICES_SIZE, bluetoothDeviceSet.size());

            List<String> pairedDeviceListFromDb = mDeviceListManager.getAllDeviceList();
            // Adding the device data to the array list
            for (BluetoothDevice bluetoothDevice : bluetoothDeviceSet) {
                if (bluetoothDevice != null) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceName = "
                            + bluetoothDevice.getName());
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_DEVICE_PAIRED_DEVICE_LIST_DEVICE_NAME,
                            bluetoothDevice.getName(), "deviceName = " + bluetoothDevice.getName());
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceID = "
                            + bluetoothDevice.getAddress());
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_DEVICE_PAIRED_DEVICE_LIST_DEVICE_ID,
                            bluetoothDevice.getAddress(), "deviceID = " + bluetoothDevice.getAddress());
                    allDeviceList.add(bluetoothDevice.getAddress());
                    DeviceData deviceData = new DeviceData();
                    deviceData.setDeviceName(bluetoothDevice.getName());
                    deviceData.setDeviceId(bluetoothDevice.getAddress());
                    deviceData.setBluetoothAddress(bluetoothDevice.getAddress());
                    deviceData.setConnectionType(DeviceServiceConstants.ConnectionType.BLUETOOTH);

                    if (pairedDeviceListFromDb != null
                            && !pairedDeviceListFromDb.contains(bluetoothDevice.getAddress())) {
                        sLogUtility.info(
                                DeviceManagerServiceLogIds.CPM_INITIALIZE_PAIRED_DEVICE_LIST_MISSING_DEVICE_FROM_DB,
                                bluetoothDevice.getAddress());
                        addDevice(deviceData);
                        // Reg CACDF-17619 HFP/BTSA self enabled after STR
                        this.mBluetoothProxy.fetchUuidsWithSdp(bluetoothDevice);
                    }

                    /**
                     * CACDF-16437 : Some times after ignition so device settings
                     *              table is null and device table has value,
                     * This is to prevent that. if device name has value and settings table is empty,
                     * that entry needs to be deleted and add it again.
                     */
                    if (!getIsSettingsTableHasValue(deviceData.getDeviceId())) {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "Settings table doesn't have value, deleting entry in both tables");
                        sLogUtility.info(DeviceManagerServiceLogIds
                               .CONNECTION_POLICY_MANAGER_INITIALIZE_PAIRED_DEVICE_LIST_NO_SETTINGS_TABLE_VALUE,
                                "Settings table doesn't have value");
                        mDeviceListManager.removeDevice(deviceData.getDeviceId());
                        addDevice(deviceData);
                    }


                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_INITIALIZE_PAIRED_DEVICE_LIST_BT_DEVICE_NULL);
                }
            }

            ArrayList<DeviceData> deviceDataList = mDeviceListManager.getAllDeviceSettings();
            for (DeviceData deviceData : deviceDataList) {
                //CACDF-97390: when capabilities are found to be null, update with current capabilities
                if (deviceData != null && deviceData.getSupportingProfiles() != null
                        && (deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_CAR_PLAY)
                        || deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_ANDROID_AUTO))) {
                    if (mConnectionManager != null && deviceData.getProjectionCapabilities() == null) {
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .CPM_INITIALIZE_PAIRED_DEVICE_LIST_CAP_IS_LOST);
                        DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(
                                deviceData.getConnectionManagerDevId());
                        if (deviceInfo != null) {
                            Set<String> currentCapabilities = deviceInfo.getCapabilities();
                            if (currentCapabilities != null && !currentCapabilities.isEmpty()) {
                                String projectionCapabilities = mProjectionProxy.getCapabilitiesString(
                                        currentCapabilities);
                                deviceData.setProjectionCapabilities(projectionCapabilities);
                                updateProjectionCapabilitiesToDlm(deviceData);
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_INITIALIZE_PAIRED_DEVICE_LIST_CAP_UPDATED_IN_DB);
                            }

                        }
                    }
                }

                boolean isUsbConnected = (deviceData.getConnectionType() == DeviceServiceConstants.ConnectionType.USB);
                String bluetoothAddress = deviceData.getBluetoothAddress();
                // Temp devices are devices with wired capability but no BT address.
                boolean isTempDevice = (bluetoothAddress == null || bluetoothAddress.isEmpty());
                int cmsId = deviceData.getConnectionManagerDevId();
                boolean shouldRemoveTempDevice = (isTempDevice && !mProjectionProxy.isCurrentlyWiredCapable(cmsId));
                // CACDF-102025: When initializing device list, remove unplugged temporary devices without BT address.
                // FRCR-1424: During device initialization on IGN ON, delete type 2 temp device if there
                // CACDF-160799 : Do not remove devices with BT address after IGN ON.
                if ((!allDeviceList.contains(deviceData.getDeviceId())
                        && ((!isUsbConnected && isTempDevice) || shouldRemoveTempDevice))
                        || DeviceUtility.isType2TempDevice(deviceData)) {
                    sLogUtility.info(DeviceManagerServiceLogIds.AOSP_LIST_SYNC_REMOVE_DEVICE, deviceData.getDeviceId());
                    mDeviceListManager.removeDevice(deviceData.getDeviceId());
                    if (mConnectionManager != null) {
                        sLogUtility.info(DeviceManagerServiceLogIds.AOSP_LIST_SYNC_REMOVE_DEVICE_ID, cmsId);
                        mConnectionManager.removeDeviceFromConnectionManagerList(cmsId);
                    } else {
                        sLogUtility.warn(DeviceManagerServiceLogIds.AOSP_LIST_SYNC_CONNECTION_MANAGER_NULL);
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    }
                }
            }

            this.mBluetoothProxy.getDeviceInfoFromDb();

            for (BluetoothDevice bluetoothDevice : bluetoothDeviceSet) {
                if (bluetoothDevice != null) {
                    DeviceData deviceData = sPairedDeviceListMap.getDeviceData(bluetoothDevice.getAddress());

                    if (deviceData != null && deviceData.getSupportingProfiles() != null) {
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_INITIALIZE_PAIRED_DEVICE_LIST_DEVICE_DB_SUPPORTING_PROFILE,
                                bluetoothDevice.getAddress() + "," + deviceData.getSupportingProfiles().toString());
                        List<Integer> deviceSupportingProfiles =
                                this.mBluetoothProxy.getSupportingProfiles(bluetoothDevice);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_INITIALIZE_PAIRED_DEVICE_LIST_DEVICE_ADAPTOR_SUPPORTING_PROFILE,
                                bluetoothDevice.getAddress() + "," + deviceSupportingProfiles.toString());
                        deviceData.setSupportingProfiles(deviceSupportingProfiles);
                        sPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
                        this.mBluetoothProxy.addBluetoothDevice(deviceData.getDeviceId(), bluetoothDevice);
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_INITIALIZE_PAIRED_DEVICE_LIST_BLUETOOTH_DEVICE_NULL);
                }
            }

            mEventProducer.notifyPairedDeviceListChanged();
            setLastConnectedPhone();
            notifyActivePhoneChanged();
            if (mDeviceListManager != null) {
                mDeviceListManager.notifySortedDeviceListChange();
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_LIST_MANAGER_IS_NULL);
            }
            //Fix for CACDF-99778
            //Notify BT ON status  only after Device list is fetched.
            mDeviceListFetched = true;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check weather the settings table has specific device entry
     * @param deviceId : Device id need to be checked
     * @return true, if settings table has entry, else false.
     */
    private boolean getIsSettingsTableHasValue(String deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_GET_IS_SETTINGS_TABLE_HAS_VALUE_DEVICE_ID,
                deviceId);
        boolean isSettingsTableContains = false;
        for (DeviceData deviceData : mDeviceListManager.getAllDeviceSettings()) {
            if (deviceData != null && deviceData.getDeviceId() != null
                    && deviceData.getDeviceId().equals(deviceId)) {
                isSettingsTableContains = true;
                break;
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_GET_IS_SETTINGS_TABLE_HAS_VALUE_NULL,
                        CPM_DEVICE_DATA_IS_NULL);
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_GET_IS_SETTINGS_TABLE_HAS_VALUE,
                isSettingsTableContains);
        return isSettingsTableContains;
    }

    /**
     * @brief Method to get the device data and settings from device DB
     */
    private void setLastConnectedPhone() {
        List<DeviceData> connectedDeviceDataList = getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
        List<String> connectedDeviceList = new ArrayList<>();
        if (!connectedDeviceDataList.isEmpty()) {
            for (DeviceData deviceData : connectedDeviceDataList) {
                connectedDeviceList.add(deviceData.getDeviceId());
            }
            if (connectedDeviceList.size() > DeviceServiceConstants.DEVICE_LIST_SIZE_ZERO) {
                mLastConnectedPhone = connectedDeviceList
                        .get(connectedDeviceList.size() - DeviceServiceConstants.ARRAY_INDEX_ONE);
            } else {
                mLastConnectedPhone = DeviceServiceConstants.STRING_EMPTY;
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_SET_LAST_CONNECTED_PHONE_LIST_NULL);
        }
    }

    /**
     * @brief Method to check whether the given profile is enabled
     * @param deviceId : Address of a device
     * @param profileType :  Profile type
     * @return boolean : true if profile is enabled, else false
     */
    @Override
    public boolean isDeviceProfileEnabled(String deviceId, int profileType) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_DEVICE_PROFILE_ENABLED_DEVICE_ID, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_IS_DEVICE_PROFILE_ENABLED_PROFILE_TYPE, profileType);
        boolean enableStatus = false;
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null && deviceData.getProfileEnableStatus() != null) {
            enableStatus = deviceData.getProfileEnableStatus().get(profileType);
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_DEVICE_PROFILE_ENABLED_PROFILE_STATUS, enableStatus);
        TraceLog.exitLog();
        return enableStatus;
    }

    /**
     * @brief Method to check whether charge only mode is enabled.
     * @param deviceId : Address of a device
     * @return boolean : true if charge only mode is enabled, else false
     */
    @Override
    public boolean isChargeOnlyModeEnabled(String deviceId) {
        TraceLog.entryLog();
        boolean enableStatus = false;
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null) {
            enableStatus = deviceData.getChargeOnlyMode();
        }
        TraceLog.exitLog();
        return enableStatus;
    }

    /**
     * @brief This method will be triggered on A2dp proxy is obtained.
     */
    @Override
    public void onA2dpProxyObtained() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "onA2dpProxyObtained");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_ON_A2DP_PROXY_OBTAINED);
        mIsA2dpProxyObtained = true;
        autoConnectRequestOnProxyObtain();
        TraceLog.exitLog();
    }

    /**
     * @brief Call back triggered when Pbap proxy is obtained.
     */
    @Override
    public void onPbapProxyObtained() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "onPbapProxyObtained");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_DEVICE_ON_PBAP_PROXY_OBTAINED);
        mIsPbapProxyObtained = true;
        autoConnectRequestOnProxyObtain();
        TraceLog.exitLog();
    }

    /**
     * @brief Call back triggered when HFP proxy is obtained.
     */
    @Override
    public void onHfpProxyObtained() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "onHfpProxyObtained");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_DEVICE_ON_HFP_PROXY_OBTAINED);
        mIsHfpProxyObtained = true;
        autoConnectRequestOnProxyObtain();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request auto connection request during startup.
     */
    private synchronized void autoConnectRequestOnProxyObtain() {
        TraceLog.entryLog();
        //CACDF-151665 : Avoid multiple projection request while getting proxy.
        boolean isLastModeAlreadyTriggered = LastModeTimer.getInstance().isIsLastModeAlreadyTriggered();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROXYOBTAIN_IS_LASTMODE_ALREADY_TRIGGERED,
                isLastModeAlreadyTriggered);
        if (isAllProxiesObtained()) {
            if (!isLastModeAlreadyTriggered) {
                checkUsbConnectionStatusProjection();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "calling "
                        + "checkUsbConnectionStatusProjection()");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_AUTO_CONNECT_REQUEST_ON_PROXY_OBTAIN_CALL_CHECK_USB);
            } else {
                /*CACDF-152700: Auto connection needs to start after cancelling LOAD_SHED. BT turns OFF
                and clients are disconnected to BTprofile during LOAD_SHED. When cancel LOAD_SHED,
                clients are connected to BTprofile and BT turns ON*/
                mIsAutoConnectBtDeviceNeedToStart = true;
                startAutoConnection(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request auto connection request during startup.
     */
    private synchronized void autoConnectRequestStartup() {
        TraceLog.entryLog();
        if (isAllProxiesObtained() && mIsAutoConnectNeeded) {
            autoConnectBtDevices();
            mIsAutoConnectNeeded = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check and notify technical error popup
     * @param profile : profile type as integer
     * @param status : connection status as integer
     * @param deviceId : device id as string
     */
    public void checkAndNotifyTechnicalErrorPopup(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_CHECK_AND_NOTIFY_TECHNICAL_ERROR_PROFILE, "profile - "
                + profile);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_CHECK_AND_NOTIFY_TECHNICAL_ERROR_STATUS, CPM_STATUS
                + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_CHECK_AND_NOTIFY_TECHNICAL_ERROR_DEVICE_ID, CPM_DEVICEID
                + deviceId);
        if (profile == DeviceConstants.PROFILE_HFP || profile == DeviceConstants.PROFILE_A2DP) {

            if (mPreviousConnectionData == null) {
                mPreviousConnectionData = new PreviousConnectionData();
                setPreviousData(profile, status, deviceId);
            } else {
                if (mPreviousConnectionData.getPreviousDeviceId() != null
                        && mPreviousConnectionData.getPreviousDeviceId().equals(deviceId)
                        && status == DeviceConstants.ConnectionState.DISCONNECTED) {
                    TraceLog.log(DeviceServiceConstants.TAG, "got disconnected status, "
                            + "checking previous connection state");
                    if (mPreviousConnectionData.getPreviousStatus() == DeviceConstants
                            .ConnectionState.CONNECTING) {
                        String currentRequest = this.mBluetoothProxy.getConnectionProgress();
                        TraceLog.log(DeviceServiceConstants.TAG, "currentRequest -  "
                                + currentRequest);
                        if (currentRequest != null
                                && this.mBluetoothProxy.getIsUserRequest(currentRequest)
                                && !mBtProfileQueueHandler.isRequestPendingForDeviceId(deviceId, profile)) {
                            //send broadcast
                            DeviceData deviceData = getDeviceData(deviceId);
                            if (deviceData != null) {
                                //CACAQ-5488 : DeviceUnAvailable Popup - PU0075.
                                if (mBluetoothProxy.isAclListContainsDeviceId(deviceId)) {
                                    TraceLog.log(DeviceServiceConstants.TAG, "sending "
                                            + "technical error popup broadcast");
                                    mEventProducer.sendTechnicalErrorPopUp(deviceData
                                            .getDeviceName(), deviceData.getDeviceId());
                                } else {
                                    mEventProducer.notifyDeviceUnAvailablePopup();
                                }
                            }

                        }
                    } else {
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_CHECK_AND_NOTIFY_TECHNICAL_ERROR_CURRENT_REQUEST_NULL,
                                "currentRequest is null ");
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "currentRequest is"
                                + " null");
                    }
                }
            }
            setPreviousData(profile, status, deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set previous data
     * @param profile : Profile type as integer
     * @param status : connection status
     * @param deviceId : Device id as string
     */
    private void setPreviousData(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DATA_PROFILE, "profile - "
                + profile);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DATA_STATUS, CPM_STATUS
                + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DATA_DEVICE_ID, CPM_DEVICEID
                + deviceId);
        mPreviousConnectionData.setPreviousDeviceId(deviceId);
        mPreviousConnectionData.setPreviousProfile(profile);
        mPreviousConnectionData.setPreviousStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to process pending items on profile status changed
     * @param profile : Profile type
     * @param status : Connection status
     * @param deviceId : Device Id
     *
     */
    public void processPendingItems(int profile, int status, String deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_PROCESS_PENDING_ITEMS_DEVICE_ID, deviceId);
        boolean isIntermediateProcessInProgress = isIntermediateProcessInProgress();
        boolean proceedProjectionStatus = mBtProfileQueueHandler.checkProceedProjectionStatus();
        if (status == DeviceConstants.ConnectionState.CONNECTED
                || status == DeviceConstants.ConnectionState.DISCONNECTED) {
            String profileName = DeviceUtility.getProfileTypeId(profile);
            if (!isIntermediateProcessInProgress || proceedProjectionStatus) {
                if (profileName != null) {
                    // CACPG-9119 - When Projection is active in one device, BTSA need to connect for
                    // other device as part of the Auto-connection feature
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_PROFILE_TYPE, profile);
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_IS_PROJECTION_ACTIVE, isAnyProjectionActive());
                    TraceLog.log(DeviceServiceConstants.TAG, "isAnyProjectionActive "
                            + isAnyProjectionActive());

                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_IS_2_4GHZ_CP_ACTIVE, isWirelessCpWifeModeSupportedDeviceActive());
                    TraceLog.log(DeviceServiceConstants.TAG, "isWirelessCpWifeModeSupportedDeviceActive "
                            + isWirelessCpWifeModeSupportedDeviceActive());

                    if (!isWirelessCpWifeModeSupportedDeviceActive()) {
                        this.mBluetoothProxy.processMapOnStatusChange(deviceId,
                                profileName, false);
                    } else {
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_CONN_POLICY_MGR_IS_2_4GHZ_CP_ACTIVE_PROCESS_PENDING);
                        TraceLog.log(DeviceServiceConstants.TAG, "2.4GHZ CP active process pending");
                        mBtProfileQueueHandler.processPendingItems();
                    }
                }
            } else {
                // CACDF-112246: clear current request from queue regardless of intermediate state
                mBtProfileQueueHandler.clearConnectionProgress(deviceId, profileName);
            }
        } else {
            // Ignore other connection states
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to check and disconnect profile
     * @param profile : Connected profile
     * @param status : Connection status
     * @param deviceId : Received device ID
     * @return disconnectionStatus : Status of disconnection.
     */
    public boolean checkAndDisconnectProfile(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_CONN_POLICY_MGR_CHK_DCNT_PROFILE_PARAMS, new Integer[]{profile, status});
        String profileName = DeviceUtility.getProfileTypeId(profile);
        String deviceIdProfileNameAllParams = this.mBluetoothProxy
                .concatDeviceIdProfileName(deviceId, profileName, false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                        false, false, DeviceServiceConstants.STRING_EMPTY);
        String deviceIdProfileName = this.mBluetoothProxy
                .getDeviceIdProfileNameConcatinated(deviceIdProfileNameAllParams);
        boolean isRequestMapContainsValue = true;
        String requestMapEntry =
                this.mBluetoothProxy.getContainsConnectionRequestKey(deviceIdProfileName);
        if (requestMapEntry == null) {
            requestMapEntry = DeviceServiceConstants.CONST_EMPTY;
            isRequestMapContainsValue = false;
        }
        // if mLastDisconnectedHfpData is null, set mPreviousData as null.
        // If non-null, then set actual value to mPreviousData
        if (!mBluetoothProxy.isLastDisconnectedHfpDataNull()) {
            mPreviousData = mBluetoothProxy.getLastDisconnectedHfpAndA2dpData();
        } else {
            mPreviousData = null;
        }
        boolean isProjectionActive = isProjectionActive(deviceId);
        boolean disconnectionStatus = false;

        //Store the disconnected details
        if (status == DeviceConstants.ConnectionState.DISCONNECTED) {
            storePreviousConnectedDetails(deviceId, profileName, profile, status);
        }
        //CACDF-68380 : Previous connection lost popup will be shown when both A2DP and AVRCP connect received
        handleAvrcpConnectionStatus(deviceId, profile, status);

        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHK_DCNT_IS_REQ_FRM_DM, isRequestMapContainsValue);
        TraceLog.log(DeviceServiceConstants.TAG, "isRequestMapContainsValue :: " + isRequestMapContainsValue);

        //Clear Previous Data on device disconnection/ Reconnection
        mBluetoothProxy.checkAndClearPreviousConnectionDetails(deviceId, status, profile);

        // Handle device connection when DM has requested the connection or cases when DM need to
        // accept the incoming connection.
        if ((isRequestMapContainsValue
                || (!this.mBluetoothProxy.isMaximumDeviceConnectedExcludedDeviceId(profile, deviceId)
                && isEnabledAndValidConnection(deviceId, profile)))
                && (status == DeviceConstants.ConnectionState.CONNECTED
                || status == DeviceConstants.ConnectionState.DISCONNECTED)) {
            if (!mIsAddedDuringPairing) {
                checkAndNotifyLostConnectionStatus(deviceId, profile, status);
            } else {
                mIsAddedDuringPairing = false;
            }
            //if connection status received is connected/disconnected it should
            // be removed from the connection request map. Intermediate status won't be considered.
            TraceLog.log(DeviceServiceConstants.TAG, "status of user requested action. "
                    + "Removing " + deviceIdProfileName + "from mConnectionRequestMap");
            this.mBluetoothProxy.removeConnectionRequest(requestMapEntry);
        } else {
            //if status is received for non user requested profile, it will be disconnected.
            TraceLog.log(DeviceServiceConstants.TAG, CPM_STATUS + status
                    + ", isProjectionActive - " + isProjectionActive);
            DeviceData deviceData = getDeviceData(deviceId);
            boolean projectionRequestOngoing = false;
            if (deviceData != null) {
                int connectionManagerId = deviceData.getConnectionManagerDevId();
                projectionRequestOngoing = mProjectionProxy.isProjectionRequestOngoing(connectionManagerId);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            }
            if ((status == DeviceConstants.ConnectionState.CONNECTED
                    || status == DeviceConstants.ConnectionState.CONNECTING)
                    && (!isProjectionActive) && !projectionRequestOngoing) {
                //If projection is active, It wont be disconnected.
                TraceLog.log(DeviceServiceConstants.TAG, "Connected "
                        + "status received for non request device. Checking other profiles active - "
                        + deviceId + ",profile- " + profileName);
                /**
                 * CACAQ-3992 : Disconnection behavior for non requested connected status
                 */
                //fix for CACDF-36916 : BTA repeats Connection / Disconnection
                // fix for CACDF-74614
                // if Max limit is reached,DM should reject the connection.
                // if profile is enabled & (connect request is pending in queue  OR other profile
                // is already connected), DM should accept the connection.
                if ((profile == DeviceConstants.PROFILE_HFP || profile == DeviceConstants.PROFILE_A2DP)
                        && (this.mBluetoothProxy.isMaximumDeviceConnectedExcludedDeviceId(profile, deviceId)
                        || !isEnabledAndValidConnection(deviceId, profile))) {
                    TraceLog.log(DeviceServiceConstants.TAG, "Other profiles not active, "
                            + "Disconnecting");
                    if (status == DeviceConstants.ConnectionState.CONNECTED) {
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_CONN_POLICY_MGR_REJECT_CONNECTION_DEVICEID, deviceId);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_CONN_POLICY_MGR_REJECT_CONNECTION_PROFILE, profileName);
                        addConnectionRequestToQueue(deviceId, profileName, DeviceConstants
                                        .ConnectionState.DISCONNECTED, false, DeviceServiceConstants
                                        .ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                                DeviceServiceConstants.STRING_EMPTY);
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "status of connection:"
                            + status);
                    disconnectionStatus = true;


                }
            }

        }
        TraceLog.exitLog();
        return disconnectionStatus;
    }

    /**
     * @brief Method to handle Avrcp connection status
     * @param deviceId : Represents the device id
     * @param profile : Represents the profile
     * @param status : Represents the connected status.
     */
    private void handleAvrcpConnectionStatus(String deviceId, int profile, int status) {
        TraceLog.entryLog();
        if (mPreviousData != null
                && profile == DeviceConstants.PROFILE_AVRCP
                && status == DeviceConstants.ConnectionState.CONNECTED
                && deviceId != null
                && mPreviousData.isA2dpConnected()
                && deviceId.equals(mPreviousData.getA2dpDeviceId())
                && !isProjectionActive(deviceId)) {
            //Send broadcast
            TraceLog.log(Log.INFO, "handleAvrcpConnectionStatus", "" + mPreviousData.printData());

            DeviceData deviceData = getDeviceData(deviceId);
            if (deviceData != null) {
                String connectedDeviceName = deviceData.getDeviceName();
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_AVRCP_CONNECTED_DEVICE_NAME, connectedDeviceName);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_AVRCP_CONNECTION_LOST_POPUP_TRIGGERED);
                mPreviousData.setA2dpDeviceId(DeviceConstants.STRING_EMPTY);
                mPreviousData.setA2dpConnected(false);
                if (this.mBluetoothProxy.isBtsaConnected(deviceId)) {
                    //Check if previous connection lost and send new connection notification
                    //and clear LastDisconnectedHfpData
                    this.mBluetoothProxy
                            .checkConnectionLostForA2dp(deviceId, DeviceConstants.PROFILE_A2DP, connectedDeviceName);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store previous connection details on Device disconnection.
     * @param deviceId : Represents the device id.
     * @param profileName : Represents the Profile name as String
     * @param profile : Represents the profile
     * @param status : Represents the connection status
     */
    private void storePreviousConnectedDetails(String deviceId, String profileName, int profile,
                                               int status) {
        TraceLog.entryLog();
        //Handle if DM waited for request pending & if profile is disabled in remote side.
        //in this scenario, disconnection will be received.
        mBluetoothProxy.checkPendingOnDeviceDisconnection(deviceId, profile);

        String deviceIdFromConnectionProgress = DeviceConstants.STRING_EMPTY;
        String profileInProgress = DeviceConstants.STRING_EMPTY;
        String connectionProgress = this.mBluetoothProxy.getLostPopupDisconnectionProgress();
        if (connectionProgress != null && !connectionProgress.isEmpty()) {
            deviceIdFromConnectionProgress = this.mBluetoothProxy.getDeviceId(connectionProgress);
            profileInProgress = this.mBtProfileQueueHandler.getProfileName(connectionProgress);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DISCONNECTION_CONN_PROGRESS,
                    connectionProgress);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DISCONNECTION_DEV_ID_CONN_PROGRESS,
                    deviceIdFromConnectionProgress);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DISCONNECTION_PROFILE_CONN_PROGRESS,
                    profileInProgress);
        }
        if (deviceId != null && !deviceId.equals(deviceIdFromConnectionProgress)
                && !profileName.equals(profileInProgress)) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PLATFORM_RQSTD_PROFILE_DISCONNECTION);
            TraceLog.log(DeviceServiceConstants.TAG, "Platform requested disconnection");
            // hfpAndA2dpData is reference to actual member variable "mLastDisconnectedHfpData" inside mBluetoothProxy
            // class.
            //CACDF-135586:Fix for PreviousConnectionData null issue
            if (profile == DeviceConstants.PROFILE_A2DP || profile == DeviceConstants.PROFILE_AVRCP) {
                if (!this.mBluetoothProxy.isLastDisconnectedHfpDataNull()) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_LAST_DISCONNECTED_HFP_DATA_NOT_NULL);
                    this.mBluetoothProxy.getLastDisconnectedHfpAndA2dpData().setA2dpConnected(false);
                    this.mBluetoothProxy.getLastDisconnectedHfpAndA2dpData().setA2dpDeviceId(
                            DeviceConstants.STRING_EMPTY);
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_LAST_DISCONNECTED_HFP_DATA_NULL);
                }
            }
            if (profile == DeviceConstants.PROFILE_HFP && this.mBluetoothProxy
                    .isDeviceHfpPreviouslyConnected(deviceId)) {
                this.mBluetoothProxy.setLastDisconnectedHfpData(profile, status, deviceId);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_SET_LAST_HFP_DISCONNECTED_DATA);
            } else if (profile == DeviceConstants.PROFILE_A2DP && this
                    .mBluetoothProxy.isDeviceA2dpPreviouslyConnected(deviceId)) {
                this.mBluetoothProxy.setLastDisconnectedA2dpData(profile, status, deviceId);
            } else {
                //Do Nothing
            }
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DM_RQSTD_PROFILE_DISCONNECTION);
            TraceLog.log(DeviceServiceConstants.TAG, "DM requested disconnection");
        }
        if (deviceId != null && deviceId.equals(deviceIdFromConnectionProgress)
                && profileName.equals(profileInProgress)) {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "DisconnectionProgress NULL");
            mBluetoothProxy.setLostPopupDisconnectionProgress(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether connection is valid connection
     * @param deviceId : represents the device ID
     * @param profile : represents the profile type.
     * @return Boolean : returns false, if DM should accept the connection.
     */
    @Override
    public boolean isEnabledAndValidConnection(String deviceId, int profile) {
        // DM need to check whether this connection is enabled and valid connection.
        // Also DM need to check whether the max limit is exceeded after accepting this connection.
        // CACDF-164179: To reject incoming connection requests of a user disconnected profile.
        return (isDeviceProfileEnabled(deviceId, profile)
                && !(isAddedToExcludedList(deviceId))
                && (!mBluetoothProxy.isMaxLimitReachedOnThisConnection(deviceId, profile)
                &&  (isRequestPendingFromDm(deviceId, profile)
                ||  isAnyOtherProfileConnectedForDevice(deviceId, profile))));
    }

    /**
     * @brief Method to check whether connection request is pending from DM side.
     * @param deviceId : represents the device ID
     * @param profile : represents the profile type.
     * @return Boolean : returns true, if request is pending from DM side.
     */
    private boolean isRequestPendingFromDm(String deviceId, int profile) {
        return mBtProfileQueueHandler.isSameRequestPendingForProfile(deviceId, profile);
    }

    /**
     * @brief Method to check whether any profile for the same device is connected or not.
     * @param deviceId : Device id for the device.
     * @param profile : represents the profile.
     * @return boolean : true if any profile for the device is connected else false.
     */
    public boolean isAnyOtherProfileConnectedForDevice(String deviceId, int profile) {
        return this.mBluetoothProxy.isAnyOtherProfileConnectedForDevice(deviceId, profile);
    }

    /**
     * @brief Method used to check whether any other CP/AA projection is active or not.
     * @param deviceId : device id
     * @return boolean : Projection active status.
     */
    @Override
    public boolean isAnyOtherProjectionActiveOrOngoing(String deviceId) {
        TraceLog.entryLog();
        //CACDF-65219 : unwanted HFP connection rejected.
        boolean status = false;
        // is projection is active OR request ongoing on any other device.
        if ((isProjectionActiveInOtherDevice(deviceId)
                || (!isProjectionRequestOngoingForDevice(deviceId)
                && mConnectionManager != null
                && mConnectionManager.isAnyProjectionRequestOngoing()))
                && getActiveProjectionProfile() != DeviceConstants.PROFILE_CAR_LIFE) {
            status = true;
        }
        TraceLog.exitLog();
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "isAnyOtherProjectionActive :"
                + status);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_OTHER_PRJN_ACTIVE, status);
        return status;
    }

    /**
     * @brief Connect PBAP profile to device
     * @param deviceId : DeviceId of device
     */
    @Override
    public void connectPbap(String deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CONNECT_PBAP, deviceId);
        BluetoothDevice device = mBluetoothProxy.getDeviceFromId(deviceId);
        mBluetoothProxy.processProfileTypePbap(DeviceConstants.ConnectionState.CONNECTED, device);
    }

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  If maximum Hfp devices (2 if multiphone enabled else 1)
     *                     connected true will return , else false
     */
    @Override
    public boolean isMaximumHfpConnected() {
        return this.mBluetoothProxy.isMaximumHfpConnected();
    }

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  If maximum Btsa devices (1)
     *                     connected true will return , else false
     */
    @Override
    public boolean isMaximumBtsaConnected() {
        return this.mBluetoothProxy.isMaximumBtsaConnected();
    }

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  true if any hfp connected else false
     */
    @Override
    public boolean isAnyHfpConnected() {
        return this.mBluetoothProxy.isAnyHfpConnected();
    }

    /**
     * @brief : Method to check if any projection is active or not
     * @return : true if projection active
     */
    public boolean isAnyProjectionActive() {
        return mProjectionProxy.isAnyProjectionActive();
    }

    /**
     * @brief : Method to check is any projection active
     * @param mapLastActiveDevice : lastactive as map
     * @return true if projection was active else false
     */
    private boolean isAnyProjectionActive(Map<String, Object> mapLastActiveDevice) {
        return mProjectionProxy.isAnyProjectionActive(mapLastActiveDevice);
    }

    /**
     * @brief Method used to start auto connection
     * @param profile : int - profile type
     * @param status : Boolean - status received
     */
    public void startAutoConnection(int profile, int status) {
        TraceLog.entryLog();
        if (isIgnitionStatusOn() && getBtOnStatus()) {
            if (profile == DeviceConstants.PROFILE_HFP || profile == DeviceConstants.PROFILE_PBAP
                    || profile == DeviceConstants.PROFILE_MAP || profile == DeviceConstants.PROFILE_A2DP
                    || profile == DeviceConstants.PROFILE_AVRCP) {
                boolean isAutoConnection = this.mBluetoothProxy.isAutoConnection();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "startAutoConnection: isAutoConnection()() - " + isAutoConnection);
                if ((status == DeviceConstants.ConnectionState.DISCONNECTED || status
                        == DeviceConstants.ConnectionState.CONNECTED) && !isAutoConnection) {
                    startTimer();
                }
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Ignition Off");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start timer
     */
    private void startTimer() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "starting timer: ");
        startAutoConnectionTimer();
    }

    /**
     * @brief Method to check if previous connection lost and send new connection notification
     * @param status : Connection status
     * @param deviceId : Device id of the connected device
     * @param profile : represents the profile type.
     */
    private void checkAndNotifyLostConnectionStatus(String deviceId, int profile, int status) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_NOTIFY_CONNECTION_STATUS, "device status - "
                + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_NOTIFY_CONNECTION_DEVICE_ID, CPM_DEVICEID
                + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST,
                "sendPreviousConnectionLostPopup broadcast ");
        if (deviceId != null && !isProjectionActive(deviceId)) {
            //Send broadcast
            DeviceData deviceData = getDeviceData(deviceId);
            if (deviceData != null) {
                String connectedDeviceName = deviceData.getDeviceName();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "sendPreviousConnectionLostPopup broadcast ,"
                                    + "Connected Device -  " + connectedDeviceName);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST,
                            "Connected Device -  " + connectedDeviceName);
                if (status == DeviceConstants.ConnectionState.CONNECTED) {
                    //Related to CACDF - 16940.
                    String currentRequest = DeviceConstants.STRING_EMPTY;
                    String deviceIdFromConnectionProgress;
                    boolean checkDeviceId = false;
                    boolean checkPreviousDeviceId = false;
                    boolean userRequest = false;
                    boolean checkPairedList = false;

                    if (!mBluetoothProxy.isLastDisconnectedHfpDataNull()) {
                        mPreviousData = mBluetoothProxy.getLastDisconnectedHfpAndA2dpData();
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "checkAndNotifyLostConnectionStatus " + mPreviousData.printData());

                        currentRequest = this.mBluetoothProxy.getLostPopupConnectionProgress();
                        deviceIdFromConnectionProgress = this.mBluetoothProxy.getDeviceId(currentRequest);
                        checkDeviceId = deviceId.equals(deviceIdFromConnectionProgress);
                        checkPreviousDeviceId = !deviceId.equals(mPreviousData
                                .getPrvDisconnectedId(profile));
                        userRequest = !this.mBluetoothProxy.getIsUserRequest(currentRequest);
                        checkPairedList = sPairedDeviceListMap.containsKey(mPreviousData.getPrvDisconnectedId(profile));
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkcurrentdeviceid -"
                                    + checkDeviceId);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "previousdeviceid -"
                                    + checkPreviousDeviceId);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isuserreq -"
                                    + userRequest);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "hfpenablestatus -"
                                    + deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_HFP));
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkexcludelist -"
                                    + checkPairedList);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_CHECK_CURRENT_DEVICE_ID, "checkcurrentdeviceid - "
                                    + checkDeviceId);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_CHECK_PREVIOUS_DEVICE_ID, "previousdeviceid  - "
                                    + checkPreviousDeviceId);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_CHECK_IS_USER_REQ, "isuserreq - "
                                    + userRequest);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_CHECK_PAIREDLIST, "checkpairedlist - "
                                    + checkPairedList);
                    } else {
                        // if mLastDisconnectedHfpData is null, set mPreviousData to null
                        mPreviousData = null;
                    }
                    // It will check current and prev disconnected device id and also ensures
                    // that it is not user interacted
                    if (!mBluetoothProxy.isLastDisconnectedHfpDataNull()
                                && checkDeviceId
                                && checkPreviousDeviceId
                                && currentRequest != null
                                && userRequest
                                && checkPairedList) {
                        PreviousConnectionData hfpAndA2dpData = mBluetoothProxy.getLastDisconnectedHfpAndA2dpData();
                        switch (profile) {

                            case DeviceConstants.PROFILE_HFP:
                                hfpAndA2dpData.setHfpConnected(true);
                                hfpAndA2dpData.setHfpConnectedId(deviceId);
                                this.mBluetoothProxy.checkConnectionLostForHfp(deviceId, profile, connectedDeviceName);
                                break;

                            case DeviceConstants.PROFILE_A2DP:
                                hfpAndA2dpData.setA2dpConnected(true);
                                hfpAndA2dpData.setA2dpDeviceId(deviceId);
                                //CACDF-68380 : Previous connection lost popup will be shown when
                                //both A2DP and AVRCP connect received from platform
                                if (this.mBluetoothProxy.isBtsaConnected(deviceId)) {
                                    this.mBluetoothProxy
                                            .checkConnectionLostForA2dp(deviceId, profile, connectedDeviceName);
                                }
                                break;

                            default:
                                //Do nothing.
                        }
                    } else {
                        // Ignore if mLastDisconnectedHfpData is null
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "Previous disconnected device and currently connected device are same");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST,
                                "sendPreviousConnectionLostPopup broadcast ",
                                "Previous disconnected device and currently connected device are same");
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to notify connection lost popup based on profiles
     * @param value : based on connected profiles hfp and a2dp
     * @param clrStatus : used to clear hfpdata
     * @param deviceName : device name
     * @param disName : disconnected device name
     */
    public void notifyConnLostPopup(String value, boolean clrStatus, String deviceName, String disName) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifytextforConnectionLost " + value);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST_BOTH,
                "sendPreviousConnectionLostPopup : " + value);

        //clear corresponding connected status on popup notification.
        this.mBluetoothProxy.clearPreviousDetails(value);
        mEventProducer.sendPreviousConnectionLostPopup(value, deviceName, disName);
        if (clrStatus) {
            this.mBluetoothProxy.clearLastDisconnectionData();
        }
    }

    /**
     * @brief Method to start autoconnection timer
     */
    private synchronized void startAutoConnectionTimer() {
        TraceLog.entryLog();
        // Check if timer is already running.
        if (mAutoConnectionTimer == null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Excluded list - " + mExcludedList.toString());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_DEVICE_START_AUTO_CONNECTION_TIMER_EXCLUDED_LIST,
                    mExcludedList.toString());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Reconnection list - " + mReconnectionList.toString());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_DEVICE_START_AUTO_CONNECTION_TIMER_RECONNECTION_LIST,
                    mReconnectionList.toString());

            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_START_AUTO_CONNECTION_TIMER_RUN);
                    boolean autoConnectEligibility = checkAutoConnectionEligibility();
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "startAutoConnectionTimer autoConnectEligibility " + autoConnectEligibility);
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_AUTO_CONNECT_ELIGIBILITY_STATUS, autoConnectEligibility);
                    if (autoConnectEligibility) {
                        autoConnectBtDevices();
                    }
                }

            };
            mAutoConnectionTimer = new Timer();
            mAutoConnectionTimer.schedule(timerTask, DeviceServiceConstants.CONST_AUTO_CONNECTION_TIMEOUT,
                    DeviceServiceConstants.CONST_AUTO_CONNECTION_TIMEOUT);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_START_AUTO_CONNECTION_TIMER_STARTED,
                    DeviceServiceConstants.CONST_AUTO_CONNECTION_TIMEOUT);
        } else {
            // Timer already running. Auto-connection trigger ignored.
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_START_AUTO_CONNECTION_TIMER_ALREADY_RUNNING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check the HFP profile connection status based on charge only mode
     * @return boolean : true if intermediate process is ongoing , else false
     */
    @Override
    public boolean isIntermediateProcessInProgress() {
        TraceLog.entryLog();
        boolean isIntermediateProcessInProgress = false;
        ArrayList<DeviceData> pairedList = new ArrayList<>(sPairedDeviceListMap.values());
        for (DeviceData deviceData : pairedList) {
            if (deviceData != null) {
                HashMap<Integer, Integer> connectionMap = deviceData.getProfileMap();
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_INTERMEDIATE_PROCESS_DEVICE, deviceData.getDeviceId());
                if (connectionMap != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_INTERMEDIATE_PROCESS_CONNECTION_MAP, connectionMap.toString());
                    if (checkIsIntermediateStatus(connectionMap, DeviceConstants.PROFILE_HFP)) {
                        isIntermediateProcessInProgress = true;
                        break;
                    }
                    if (checkIsIntermediateStatus(connectionMap, DeviceConstants.PROFILE_PBAP)) {
                        isIntermediateProcessInProgress = true;
                        break;
                    }
                    if (checkIsIntermediateStatus(connectionMap, DeviceConstants.PROFILE_A2DP)) {
                        isIntermediateProcessInProgress = true;
                        break;
                    }
                    if (checkIsIntermediateStatus(connectionMap, DeviceConstants.PROFILE_AVRCP)) {
                        isIntermediateProcessInProgress = true;
                        break;
                    }
                    if (mProjectionProxy.isProjectionRequestOngoing(deviceData
                            .getConnectionManagerDevId())) {
                        isIntermediateProcessInProgress = true;
                        break;
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "connectionMap is null");
                }

            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            }
        }
        TraceLog.log(DeviceServiceConstants.TAG, "isIntermediateProcessInProgress :"
                + isIntermediateProcessInProgress);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DEVICE_START_IS_INTERMEDIATE_PROCESS,
                isIntermediateProcessInProgress);
        TraceLog.exitLog();
        return isIntermediateProcessInProgress;
    }

    /**
     * @brief Method used to check the IntermediateStatus
     * @param connectionMap : Connection map hashmap
     * @param profileType : ProfileTye as integer
     * @return boolean : true if intermediate  , else false
     */
    private boolean checkIsIntermediateStatus(HashMap<Integer, Integer> connectionMap,
                                              int profileType) {
        Boolean status = ((connectionMap.get(profileType) == DeviceConstants.ConnectionState.CONNECTING)
                || (connectionMap.get(profileType) == DeviceConstants.ConnectionState.DISCONNECTING));
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHECK_IS_INTERMEDIATE_STATUS,
                new Integer[]{profileType, status ? DeviceServiceConstants
                        .INTEGER_TRUE : DeviceServiceConstants.INTEGER_FALSE});
        return status;
    }

    /**
     * @brief Method to notifies when a USB device is disconnected.
     * @param connectionManagerId : ConnectionManager devId.
     */
    public void onUsbDeviceDetached(int connectionManagerId) {
        TraceLog.entryLog();
        DeviceData deviceData = getDeviceDataFromDevId(connectionManagerId);
        if (deviceData != null) {
            // CACDF-160969 : Remove call wait listener when USB device unplugged.
            mPhoneServiceInterface.unRegisterCallWaitListener();
            // Detached device
            mEventProducer.notifyUsbDeviceDetached(deviceData);
            // When temporary device is unplugged, it should be removed from DM list
            if (DeviceUtility.isTempDevice(deviceData)) {
                removeDevice(deviceData.getDeviceId());
            } else {
                // ignore for normal devices
            }
        } else {
            // Other devices
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_ON_USB_DEVICE_DETACHED_NULL_DEVICE, connectionManagerId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Remove device from DM, CMS and AOSP
     * @param deviceId : Id of device
     */
    public void removeDevice(String deviceId) {
        if (deviceId != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_REMOVE_DEVICE, deviceId);
            setLastRemovedDeviceId(deviceId);
            deleteDeviceAndNotify(deviceId, false);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_REMOVE_DEVICE, LOG_NULL_DEVICE);
        }
    }

    /**
     * @brief Returns current active call list from Phone Service
     * @return List of {@link CallData}
     */
    @Override
    public List<CallData> getCurrentCallList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getCurrentCallList();
    }

    /**
     * @brief Returns device data corresponding to given connection manager id
     * @param deviceId : Connection manager id
     * @return DeviceData
     */
    @Override
    public DeviceData getDeviceDataFromDevId(int deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_DEVICEDATA_FROM_ID_DEV_ID, deviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDeviceDataFromDevId deviceId" + deviceId);
        DeviceData deviceData = null;
        for (DeviceData device : sPairedDeviceListMap.values()) {
            if (device != null && device.getConnectionManagerDevId() == deviceId) {
                deviceData = device;
                break;
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getDeviceDataFromDevId sPairedDeviceListMap" + sPairedDeviceListMap);
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDeviceDataFromDevId deviceData"
                    + deviceData.toString());
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_DEVICEDATA_FROM_ID_DEV_DATA, deviceData.toString());
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDeviceDataFromDevId deviceData is null");
        }
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief Method used to disconnect bt profiles.
     * @param currentDeviceId : device id
     * @param currentProfileType : profile type.
     */
    @Override
    public void forceDisconnectProfile(String currentDeviceId, String currentProfileType) {
        this.mBluetoothProxy.forceDisconnectProfile(currentDeviceId, currentProfileType);
    }

    /**
     * @brief Method used to check if any projection request ongoing on the device.
     * @param deviceId : device id to be checked.
     * @return boolean : Status for the same.
     */
    @Override
    public boolean isAnyProjectionRequestOngoingForDevice(String deviceId) {
        TraceLog.entryLog();
        boolean projectionStatus = false;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_PRJN_ONGOING_DEVICE_ID, deviceId);
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null && mConnectionManager != null) {
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            projectionStatus = mConnectionManager.isProjectionRequestOngoing(connectionManagerId);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_PRJN_ONGOING_CONN_MNGR_ID, connectionManagerId);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_PRJN_ONGOING_FOR_DEV_STATUS, projectionStatus);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CM_DEVICEID
                    + connectionManagerId + "deviceId = " + deviceId + "projectionStatus = "
                    + projectionStatus);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
        }
        return projectionStatus;
    }

    /**
     * @brief Method checks whether deviceId is present in DB
     * @param connectionManagerDevId : Connection manager Device Id
     * @return boolean : true if deviceId if present in DB
     */
    @Override
    public boolean isDeviceInDb(int connectionManagerDevId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CM_DEVICEID + connectionManagerDevId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB_DEVICE_ID,
                connectionManagerDevId,
                CPM_CM_DEVICEID + connectionManagerDevId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB_ADDRESS);
        boolean isDeviceInDb = false;
        if (connectionManagerDevId != DeviceServiceConstants.INDEX_MINUS_ONE
                && mDeviceListManager.checkConnectionManagerIdInDb(connectionManagerDevId)) {
            if (sPairedDeviceListMap != null && !sPairedDeviceListMap.isEmpty()) {
                Set<String> deviceAddressList = sPairedDeviceListMap.keySet();
                for (String deviceAddress : deviceAddressList) {
                    DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceAddress);
                    if (deviceData != null
                            && deviceData.getConnectionManagerDevId() == connectionManagerDevId) {
                        isDeviceInDb = true;
                        break;
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DIV_DATA_NULL);
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_DEV_START_IS_DEVICE_IN_DB_DEV_DATA_NULL);
                    }
                }
                // CACDF-75740: to check device in DB if paired device list not available and
                // BT status is OFF
            } else if ((sPairedDeviceListMap == null || sPairedDeviceListMap.isEmpty())
                    && !getBtOnStatus()) {

                isDeviceInDb = true;
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_DEV_ID_NOT_IN_LIST_BUT_IN_DB);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "sPairedDeviceListMap is"
                        + " empty but deviceID in DB");
            } else {
                //do nothing
            }

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "sPairedDeviceListMap is null or empty ");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB_PAIRED_LIST_EMPTY);
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isDeviceInDb = " + isDeviceInDb);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB, isDeviceInDb,
                "isDeviceInDb = " + isDeviceInDb);
        return isDeviceInDb;
    }

    /**
     * @brief Invoked Connection manager id is updated for a device
     * @param macAddress : BT Mac address of device
     * @param cmsDevId : Connection manager id of device
     */
    @Override
    public void onCmsDeviceIdUpdated(String macAddress, int cmsDevId) {
        TraceLog.entryLog();
        mDeviceListManager.setConnectionManagerDevId(macAddress, cmsDevId);
        DeviceData deviceData = getDeviceData(macAddress);
        if (deviceData != null) {
            deviceData.setConnectionManagerDevId(cmsDevId);
            sPairedDeviceListMap.put(macAddress, deviceData);
            notifyDeviceDataWhenChanged(deviceData);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to device data changed to HMI.
     * @param deviceData : Instance of deviceData.
     */
    private synchronized void notifyDeviceDataWhenChanged(DeviceData deviceData) {
        boolean isChanged = false;
        if (deviceData != null) {
            DeviceData lastNotifiedData = mNotifiedDeviceListMap.getDeviceData(deviceData.getDeviceId());
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_DATA, deviceData.toString());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_Dev_data"
                    + deviceData.toString());
            if (lastNotifiedData != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_LAST_NOTIFIED_DEVICE_DATA,
                        lastNotifiedData.toString());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_last_notified_Dev_data"
                        + lastNotifiedData.toString());
                if (!deviceData.equals(lastNotifiedData)) {
                    isChanged = true;
                }
            } else {
                isChanged = true;
            }
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_DATA_IS_CHANGED, isChanged);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Dev_data_Is_Changed" + isChanged);
            if (isChanged) {
                mEventProducer.notifyDeviceDataStatus(deviceData);
            }
            mNotifiedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        }
    }

    /**
     * @brief Method for update capabilities of bluetooth device
     * @param deviceInfo : DeviceInformation
     */
    @Override
    public void onBluetoothDeviceCapabilitiesChanged(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        if (deviceInfo != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_ON_BT_CAP_CHANGED,
                    deviceInfo.getId());
            DeviceData deviceData = getDeviceDataFromDevId(deviceInfo.getId());
            if (deviceData != null) {
                updateProjectionCapabilities(deviceData, deviceInfo.getCapabilities(),
                        DeviceServiceConstants.ConnectionType.BLUETOOTH);
                mEventProducer.notifyOnBluetoothDeviceCapabilitiesChanged(deviceData.getDeviceId());
                notifyDeviceDataWhenChanged(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_ON_BT_CAP_CHANGED_NULL, LOG_NULL_DEVICE);
            }

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_ON_BT_CAP_CHANGED_NULL, CPM_DEV_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify pairing success status to HMI.
     * @param btAddress : Device MAC address
     * @param connectionManagerDevId : Device connectionManager Id.
     */
    @Override
    public void notifyPairingSuccessStatus(String btAddress, int connectionManagerDevId) {
        TraceLog.entryLog();
        DeviceData deviceData = null;
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_NOTIFY_PAIRING_SUCCESS_STATUS_DEVICE,
                connectionManagerDevId);
        if (btAddress != null && !btAddress.isEmpty()) {
            deviceData = getDeviceData(btAddress);
        } else if (connectionManagerDevId != DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID) {
            deviceData = getDeviceDataFromDevId(connectionManagerDevId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device have no a valid btAddress and "
                    + "connectionManager id");
        }
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notify pairing success status to hmi");
            notifyPairingStatus(DeviceConstants.SUCCESS, deviceData);
            //CACDF-72877 : Pairing not happened due to auto-connection.
            this.mBluetoothProxy.setPairingProgressStatus(false);
            enableScanMode(false, false);
            mIsBonding = false;
            startAutoConnection(DeviceConstants.PROFILE_HFP,
                    DeviceConstants.ConnectionState.DISCONNECTED);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief : This method will called when a bluetooth device is found
     * @param bluetoothDevice : Instance of BluetoothDevice
     */
    public void actionBluetoothDeviceFound(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        boolean added = this.mBluetoothProxy.notifyFoundBluetoothDevice(bluetoothDevice);
        if (added) {
            mEventProducer.notifyBluetoothDeviceFound(this.mBluetoothProxy
                    .getBluetoothFoundDeviceList());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when new device is found
     */
    public void notifyBluetoothDiscoveryFinished() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_LOCATION_MODE_DISABLED);
        //As per CACDF-146248, avoiding the location mode OFF.
        //RACDF-1207: need to disable LOCATION_MODE after finishing discovery mode.
        //Settings.Secure.putInt(mContext.getContentResolver(), Settings.Secure.LOCATION_MODE,
        //Settings.Secure.LOCATION_MODE_OFF);
        mEventProducer.notifyBluetoothDiscoveryFinished(this.mBluetoothProxy
                .getBluetoothFoundDeviceList());
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to add usb device information to DB.
     * @param deviceInfo : Instance of DeviceInformation.
     * @param deviceAddress : DeviceAddress.
     * @param cpProjectionRequestCalled : true if CP projection request called during max device case
     */
    private void addUsbDeviceToDb(DeviceInformation deviceInfo, String deviceAddress,
                                  boolean cpProjectionRequestCalled) {
        TraceLog.entryLog();
        if (deviceInfo != null) {

            if (deviceAddress != null && !deviceAddress.isEmpty()) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_CP_WIRED_PROJECTION_REQUESTED,
                        cpProjectionRequestCalled);
                DeviceData deviceData = new DeviceData();
                deviceData.setDeviceId(deviceAddress);
                deviceData.setDeviceName(deviceInfo.getName());
                deviceData.setConnectionManagerDevId(deviceInfo.getId());
                deviceData.setConnectionType(DeviceServiceConstants.ConnectionType.USB);
                deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, false);
                deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP, false);
                deviceData.setCpProjectionRequestCalledMaxDevice(cpProjectionRequestCalled);
                String usbSerialNumber
                        = deviceInfo.getExtraData(DeviceServiceConstants.DeviceInfo.USB_ID);
                if (usbSerialNumber != null && !usbSerialNumber.isEmpty()) {
                    deviceData.setUsbSerialNumber(usbSerialNumber);
                }
                String btAddress = this.mBluetoothProxy.getBluetoothAddress(deviceInfo);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "btAddress = [" + btAddress + "]");
                if (btAddress != null && !btAddress.isEmpty()) {
                    deviceData.setDeviceId(btAddress);
                    deviceData.setBluetoothAddress(btAddress);
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "btAddress is null or empty");
                }
                // CACDF-37107 : Setting the DND status with the global DND status during a newly wired connection
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Global_DND_Status:" + mGlobalDndStatus);
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_ADD_USB_TO_DB_GLOBAL_DND_STATUS, mGlobalDndStatus);
                if (mGlobalDndStatus) {
                    deviceData.setDndStatus(mGlobalDndStatus);
                }
                addDevice(deviceData);
                sPairedDeviceListMap.put(deviceAddress, deviceData);
                mEventProducer.notifyPairedDeviceListChanged();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DeviceData" + deviceData
                        .toString());
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceAddress "
                        + deviceAddress);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_DEVICE_START_ADD_DEVICE_TO_DB_DEVICE_ADDRESS,
                        deviceAddress, "deviceAddress " + deviceAddress);
            }

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceInfo null ");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_DEVICE_START_ADD_DEVICE_TO_DB_DEVICE_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle profile connection changes
     * @param profile : profile
     * @param status : connection status
     * @param device : device
     */
    public void notifyAndHandleAssociatedProfileDisconnection(int profile, int status, BluetoothDevice device) {
        updateProfileStatus(profile, status, device.getAddress());

        switch (profile) {
            case DeviceConstants.PROFILE_HFP:
                mEventProducer.notifyHfpConnectionStateChanged(device, status);
                // Handle the PBAP disconnection when HFP is disconnected
                if (status == DeviceConstants.ConnectionState.DISCONNECTED) {
                    this.mBluetoothProxy.addDisconnectPbapToQueue(device.getAddress());
                    this.mBluetoothProxy.addDisconnectMapToQueue(device.getAddress());
                } else {
                    // Do nothing
                }
                break;
            case DeviceConstants.PROFILE_PBAP:
                mEventProducer.notifyPbapConnectionStateChanged(device, status);
                break;
            case DeviceConstants.PROFILE_MAP:

                break;
            case DeviceConstants.PROFILE_A2DP:
                // Handle the AVRCP disconnection when A2DP is disconnected.
                if (status == DeviceConstants.ConnectionState.DISCONNECTED) {
                    this.mBluetoothProxy.addDisconnectAvrcpToQueue(device.getAddress());
                } else {
                    // Do nothing
                }
                mEventProducer.notifyA2dpConnectionStateChanged(device, status);
                break;
            case DeviceConstants.PROFILE_AVRCP:
                mEventProducer.notifyAvrcpConnectionStateChanged(device, status);
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "default case");
                break;
        }
    }

    /**
     * @brief Method used to update profile MAP based on profile
     * @param profile : BT profile
     * @param status : connection status
     * @param device : device
     * @param deviceData : deviceData
     */
    public void updateMapAndHandleStateChange(int profile, int status, BluetoothDevice device, DeviceData deviceData) {
        sLogUtility.info(DeviceManagerServiceLogIds.UPDATE_MAP_PROFILE,
                new Integer[]{profile, status});
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_PROFILE + profile
                + "], status = [" + status + "]");
        if (deviceData != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.UPDATE_MAP_DEVICE_DATA, deviceData.getDeviceId());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "devicedata = " + deviceData.getDeviceId());
        }
        switch (profile) {
            case DeviceConstants.PROFILE_HFP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                handleHfpStateChange(device, status);
                break;
            case DeviceConstants.PROFILE_PBAP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                handlePbapStateChange(device, status);
                break;
            case DeviceConstants.PROFILE_MAP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                handleMapStateChange(device, status);
                break;
            case DeviceConstants.PROFILE_A2DP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                handleA2dpStateChange(device, status);
                break;
            case DeviceConstants.PROFILE_AVRCP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                handleAvrcpStateChange(device, status);
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "default case");
                break;
        }
    }

    /**
     * @brief Method used to update profile MAP based on profile connection status
     * @param profile : profile
     * @param status : connection status
     * @param device : device
     * @param deviceData : deviceData
     */
    public void updateMapAndHandleAssociatedProfileDisconnection(int profile, int status,
                                                                 BluetoothDevice device, DeviceData deviceData) {
        switch (profile) {
            case DeviceConstants.PROFILE_HFP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                this.mBluetoothProxy.addDisconnectPbapToQueue(device.getAddress());
                this.mBluetoothProxy.addDisconnectMapToQueue(device.getAddress());
                this.mBluetoothProxy.addDisconnectHfpToQueue(device.getAddress());
                break;

            case DeviceConstants.PROFILE_PBAP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                this.mBluetoothProxy.addDisconnectPbapToQueue(device.getAddress());
                break;

            case DeviceConstants.PROFILE_MAP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                this.mBluetoothProxy.addDisconnectMapToQueue(device.getAddress());
                break;

            case DeviceConstants.PROFILE_A2DP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                this.mBluetoothProxy.addDisconnectA2dpToQueue(device.getAddress());
                this.mBluetoothProxy.addDisconnectAvrcpToQueue(device.getAddress());
                break;
            case DeviceConstants.PROFILE_AVRCP:
                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                this.mBluetoothProxy.addDisconnectAvrcpToQueue(device.getAddress());
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Default Case : ");
                break;
        }

    }

    /**
     * @brief method used to check if a valid HFp connection or not
     * @param deviceData : deviceData
     * @param enableStatus : status
     * @return boolean : status for the same
     */
    public boolean isValidHfpConnection(DeviceData deviceData, boolean enableStatus) {
        List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
        boolean androidAutoProfileEnableStatus = false;
        boolean androidAutoProjectionIsActive = false;
        if (supportingProfiles != null && supportingProfiles.contains(DeviceConstants
                .PROFILE_ANDROID_AUTO) && mConnectionManager != null) {
            HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
            androidAutoProfileEnableStatus = profileEnableStatus.get(DeviceConstants.PROFILE_ANDROID_AUTO);
            androidAutoProjectionIsActive = mConnectionManager.isProjectionActive(deviceData
                    .getBluetoothAddress());
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "Supporting profiles is empty or mConnectionManager is null");
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "androidAutoProfileEnableStatus: "
                + androidAutoProfileEnableStatus + "androidAutoProjectionIsActive: "
                + androidAutoProjectionIsActive);
        return enableStatus || (androidAutoProfileEnableStatus)
                || isValidAndEnabledConnection(deviceData, mProjectionProxy
                .isProjectionRequestOngoing(deviceData.getConnectionManagerDevId()));
    }

    /**
     * @briewf Method used to check if valid connection and enabled
     * @param deviceData : devicedata
     * @param enableStatus : status
     * @return boolean : status
     */
    public boolean isValidAndEnabledConnection(DeviceData deviceData, boolean enableStatus) {
        return (!mIsScanMode || (mDevice != null
                && mDevice.getAddress() != null && mDevice.getAddress()
                .equals(deviceData.getDeviceId())));
    }

    /**
     * @brief Method to force update capabilities when hfp is connected
     * @param profile : Connection type
     * @param status : Connection status
     * @param deviceData : DeviceData of respective device
     */
    public void forceUpdateCapabilitiesOnHfpConnection(int profile, int status, DeviceData deviceData) {
        this.mBluetoothProxy.forceUpdateCapabilitiesOnHfpConnection(profile, status, deviceData);
    }

    /**
     * @brief Method used to check the Projection profile connection status based
     *        on charge only mode.
     * @param profile : Profile whose state is changed.
     * @param status : Current profile connection status.
     */
    public void onProjectionProfileStatusChanged(String deviceId, int profile,
                                                  @DeviceConstants.ConnectionState int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_PROFILE + profile
                + "], status = [" + status + "], deviceId = [" + deviceId + "]");

        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_ON_PROJECTION_PROFILE_STATUS_CHANGED_PROFILE,
                profile, CPM_PROFILE + profile + "] ");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_ON_PROJECTION_PROFILE_STATUS_CHANGED_STATUS,
                status, CPM_VAL_STAT + status + "] ");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHANGED_DEVICE_ID,
                deviceId, CPM_DEV_ID_VAL + deviceId + "] ");
        if (deviceId != null) {
            DeviceData deviceData = getDeviceData(deviceId);
            if (deviceData != null) {
                int profileType = mProjectionProxy.getProjectionProfileType(profile);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "onProjectionProfileStatusChanged profileType " + profileType);
                if (profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                    if (deviceId.equals(mBtProfileQueueHandler.getUserReauthenticateDevice())
                            && (status == DeviceConstants.ConnectionState.CONNECTED
                            || status == DeviceConstants.ConnectionState.DISCONNECTED)
                            && (profileType == DeviceConstants.PROFILE_ANDROID_AUTO
                            || profileType == DeviceConstants.PROFILE_CAR_PLAY)) {
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_USER_REQ_PROJECTION_DEVICE_ID_NULL);
                        mBtProfileQueueHandler.setUserReauthenticateDevice(null);
                    }
                    this.mBluetoothProxy.checkAndClearPreviousConnectionData(status);
                    boolean enableStatus = deviceData.getProfileEnableStatus().get(profileType);
                    boolean chargeOnlyMode = deviceData.getChargeOnlyMode();
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHARGE_ONLY_MODE,
                            "chargeOnlyMode " + chargeOnlyMode + " enableStatus " + enableStatus);
                    if (enableStatus) {
                        // CACDF-64401 : Do not disconnect CarLife if charge only mode is true
                        if (!chargeOnlyMode
                                || profileType == DeviceConstants.PROFILE_CAR_LIFE) {
                            handleProjectionStateChange(deviceData, profile, status);
                        } else {
                            if (status == DeviceConstants.ConnectionState.CONNECTED) {
                                this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profileType);
                                mProjectionProxy.addProjectionToQueue(deviceData, profileType,
                                        DeviceConstants.ConnectionState.DISCONNECTED,
                                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                                        false, DeviceServiceConstants.CONST_EMPTY);
                            } else {
                                updateProfileStatus(profileType, status, deviceId);
                            }
                        }
                    } else {
                        if (status == DeviceConstants.ConnectionState.CONNECTED) {
                            this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profileType);
                            String activeCapability = getActiveCapability(deviceData);
                            // If profile enable status is false do not disconnect wired projection
                            // CACDF-64401 : Do not disconnect CarLife if charge only mode is true
                            if (activeCapability != null
                                    && (activeCapability.equals(DeviceServiceConstants.Capability.CARPLAY)
                                    || activeCapability.equals(DeviceServiceConstants.Capability.ANDROID_AUTO)
                                    || activeCapability.equals(DeviceServiceConstants.Capability.CARLIFE))
                                    && (!chargeOnlyMode
                                    || profileType == DeviceConstants.PROFILE_CAR_LIFE)) {
                                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                        "Not disconnecting wired projection");
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_ON_PROJ_PROF_STATUS_CHANGED_NOT_DISCONNECT_PROJ);
                                // Do not disconnect projection
                            } else {
                                // Disconnect projection
                                mProjectionProxy.addProjectionToQueue(deviceData, profileType,
                                        DeviceConstants.ConnectionState.DISCONNECTED,
                                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                                        false, DeviceServiceConstants.CONST_EMPTY);
                            }
                        } else {
                            updateProfileStatus(profileType, status, deviceId);
                        }
                        // Set last active state for disabled projection devices
                        // Fix for CACDF-109253 : Update disconnected state to DB
                        if (isIgnitionStatusOn() && mProjectionProxy.isProjectionProfile(profile)
                                && !isProjectionActiveInOtherDevice(deviceData.getDeviceId())) {
                            setLastActiveState(deviceData.getDeviceId(), profile, status);
                        } else {
                            // Do not clear last active state if ignition is off, or if not projection profile,
                            // or if projection is disconnected
                        }
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHANGED_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "BluetoothDevice is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHANGED_BT_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Return active capability
     * @param deviceData : Instance of {@link DeviceData}
     * @return active capability
     */
    private String getActiveCapability(DeviceData deviceData) {
        TraceLog.entryLog();
        String activeCap = null;
        if (deviceData != null && mConnectionManager != null) {
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            activeCap = mConnectionManager.getActiveCapability(connectionManagerId);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_ACTIVE_CAP_DEVICE,
                    connectionManagerId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONNECTION_MANAGER_ID + connectionManagerId + "]");
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "activeCap = [" + activeCap + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_ACTIVE_CAP, activeCap);
        TraceLog.exitLog();
        return activeCap;
    }

    /**
     * @brief Method to validate connection change
     * @param deviceId : Address of the device
     * @param finalStatus : Final status (Connect/Disconnect)
     * @param profileType : Profile type
     */
    @Override
    public boolean validateConnectionChange(String deviceId, int finalStatus, String profileType) {
        TraceLog.entryLog();
        boolean status = false;
        DeviceData deviceData = getDeviceData(deviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profileType :" + profileType
                + " deviceId : " + deviceId + " finalStatus : " + finalStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE,
                "device=" + deviceId + ", profile=" + profileType + ", finalStatus=" + finalStatus);
        switch (profileType) {
            case DeviceServiceConstants.PROFILE_TYPE_HFP:
                int hfpStatus = getConnectionStatus(deviceId, DeviceConstants.PROFILE_HFP);
                if (hfpStatus != finalStatus) {
                    status = true;
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_PBAP:
                int pbapStatus = getConnectionStatus(deviceId,
                        DeviceConstants.PROFILE_PBAP);
                if (pbapStatus != finalStatus) {
                    status = true;
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_MAP:
                int mapStatus = getConnectionStatus(deviceId, DeviceConstants.PROFILE_MAP);
                if (mapStatus != finalStatus) {
                    status = true;
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO:
                if (mConnectionManager != null) {
                    int androidAutoProjectionStatus = mConnectionManager
                            .getProjectionProfileConnectionStatus(deviceData,
                                    DeviceConstants.PROFILE_ANDROID_AUTO);
                    if (androidAutoProjectionStatus != finalStatus) {
                        status = true;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_ADROID_AUTO_CONNECTION_MGR_NULL);
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY:
                if (mConnectionManager != null) {
                    int carPlayProjectionStatus = mConnectionManager
                            .getProjectionProfileConnectionStatus(deviceData,
                                    DeviceConstants.PROFILE_CAR_PLAY);
                    if (carPlayProjectionStatus != finalStatus) {
                        status = true;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_CAR_PLAY_CONNECTION_MGR_NULL);
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE:
                if (mConnectionManager != null) {
                    int carLifeProjectionStatus = mConnectionManager
                            .getProjectionProfileConnectionStatus(deviceData,
                                    DeviceConstants.PROFILE_CAR_LIFE);
                    if (carLifeProjectionStatus != finalStatus) {
                        status = true;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_CAR_LIFE_CONNECTION_MGR_NULL);
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_A2DP:
                int a2dpStatus = getConnectionStatus(deviceId,
                        DeviceConstants.PROFILE_A2DP);
                if (a2dpStatus != finalStatus) {
                    status = true;
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_AVRCP:
                int avrcpStatus = getConnectionStatus(deviceId,
                        DeviceConstants.PROFILE_AVRCP);
                if (avrcpStatus != finalStatus) {
                    status = true;
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_IPOD:
                status = true;
                break;
            case DeviceServiceConstants.PROFILE_TYPE_MTP:
                status = true;
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "DeviceManager ConPolicyMgr validateConnectionChange unhandled profile type");
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_INVALID_CASE,
                        "DeviceManager ConPolicyMgr validateConnectionChange unhandled profile type");
                break;
        }

        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "status :" + status);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_STATUS,
                status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to process the profile from queue
     * @param deviceId : Address of the device
     * @param finalStatus : Final status (Connect/Disconnect)
     * @param profileType : Profile type
     * @param isProjectionAutoConnection : true if projection auto connection request, else false
     * @param isLastModeRequest : boolean denote if the request is from last mode or not
     * @param lastActiveCapability : String denotes last active capability
     * @param isAutoconnection : true if the request is HFP or A2DP auto connection otherwise false
     */
    @Override
    public void processProfileFromMap(String deviceId, int finalStatus, String profileType,
                                      boolean isProjectionAutoConnection, String connectionRequestType,
                                      boolean isLastModeRequest, String lastActiveCapability,
                                      boolean isAutoconnection) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "deviceId :" + deviceId
                        + " finalStatus :" + finalStatus
                        + " profileType : " + profileType
                        + " isProjectionAutoConnection : " + isProjectionAutoConnection
                        + " connectionRequestType : " + connectionRequestType);

        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_DEVICE_ID,
                deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_FINAL_STATUS,
                finalStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE,
                profileType);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROCESS_PROFILE_FROM_MAP_IS_PROJECTION_AUTO,
                isProjectionAutoConnection);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROCESS_PROFILE_FROM_MAP_CONNECTION_REQUEST_TYPE,
                connectionRequestType);

        BluetoothDevice device = null;
        if (!profileType.equals(DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO)
                && !profileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY)
                && !profileType.equals(DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE)
                && !profileType.equals(DeviceServiceConstants.PROFILE_TYPE_IPOD)
                && !profileType.equals(DeviceServiceConstants.PROFILE_TYPE_MTP)) {
            device = this.mBluetoothProxy.getDeviceFromId(deviceId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Projection type: " + profileType);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROJECTION_TYPE,
                    profileType, "Projection type: " + profileType);
        }
        switch (profileType) {
            // Process HFP profile from queue
            case DeviceServiceConstants.PROFILE_TYPE_HFP:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Process Profile type HFP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_HFP,
                        deviceId + " isAutoconnection " + isAutoconnection);
                this.mBluetoothProxy.processProfileTypeHfp(finalStatus, device, isAutoconnection);
                break;
            // Process PBAP profile from queue
            case DeviceServiceConstants.PROFILE_TYPE_PBAP:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Process Profile type PBAP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_PBAP,
                        deviceId);
                this.mBluetoothProxy.processProfileTypePbap(finalStatus, device);
                break;
            // Process MAP profile from queue
            case DeviceServiceConstants.PROFILE_TYPE_MAP:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Process Profile type MAP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_MAP,
                        deviceId);
                this.mBluetoothProxy.processProfileTypeMap(finalStatus, device);
                break;
            // Process A2DP from queue
            case DeviceServiceConstants.PROFILE_TYPE_A2DP:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Process Profile type A2DP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_A2DP,
                        deviceId + " isAutoconnection " + isAutoconnection);
                this.mBluetoothProxy.processProfileTypeA2dp(finalStatus, device, isAutoconnection);
                break;
            // Process AVRCP from queue
            case DeviceServiceConstants.PROFILE_TYPE_AVRCP:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Process Profile type AVRCP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_AVRCP,
                        deviceId);
                this.mBluetoothProxy.processProfileTypeAvrcp(finalStatus, device);
                break;
            // Process Projection profiles from queue
            case DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO:
                if (isLastModeRequest) {
                    requestProjectionLastMode(deviceId, lastActiveCapability);
                } else {
                    processProjectionProfileTypes(deviceId, DeviceConstants.PROFILE_ANDROID_AUTO,
                            finalStatus, isProjectionAutoConnection, connectionRequestType);
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_CAR_PLAY:
                if (isLastModeRequest) {
                    requestProjectionLastMode(deviceId, lastActiveCapability);
                } else {
                    processProjectionProfileTypes(deviceId, DeviceConstants.PROFILE_CAR_PLAY,
                            finalStatus, isProjectionAutoConnection, connectionRequestType);
                }
                break;
            case DeviceServiceConstants.PROFILE_TYPE_CAR_LIFE:
                processProjectionProfileTypes(deviceId, DeviceConstants.PROFILE_CAR_LIFE,
                        finalStatus, isProjectionAutoConnection, connectionRequestType);
                break;
            case DeviceServiceConstants.PROFILE_TYPE_IPOD:
                if (isLastModeRequest) {
                    requestProjectionLastMode(deviceId, lastActiveCapability);
                } else {
                    processProjectionProfileTypes(deviceId, DeviceConstants.PROFILE_IPOD,
                            finalStatus, isProjectionAutoConnection, connectionRequestType);
                }
                break;

            case DeviceServiceConstants.PROFILE_TYPE_MTP:
                if (isLastModeRequest) {
                    requestProjectionLastMode(deviceId, lastActiveCapability);
                } else {
                    processProjectionProfileTypes(deviceId, DeviceConstants.PROFILE_MTP,
                            finalStatus, isProjectionAutoConnection, connectionRequestType);
                }
                break;
            default:
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_DEFAULT_PROFILE_TYPE,
                        "ConPolicyMgr processProfileFromMap default profile");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to request projection if the request is last mode
     * @param deviceId : String manager dev id
     * @param lastActiveCapability : String last active capability
     */
    private void requestProjectionLastMode(String deviceId, String lastActiveCapability) {
        if (mConnectionManager != null) {
            if (deviceId != null && !deviceId.isEmpty()) {
                try {
                    int connectionMangerDevId = Integer.parseInt(deviceId);
                    if (mConnectionManager.getDeviceInfo(connectionMangerDevId) != null) {
                        String currentCapability = getCurrentCapability(connectionMangerDevId, lastActiveCapability);
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_REQUEST_PROJECTION_LAST_MODE_DEVICE,
                                LOG_PARAM_DEVICE_ID + deviceId + LOG_PARAM_LAST_ACTIVE_CAP + lastActiveCapability
                                + LOG_PARAM_CURRENT_CAP + currentCapability);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "currentCapability = " + currentCapability);

                        int firstAction = DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE;
                        int secondAction = DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE;
                        boolean isDeviceInUsb = checkDevicePresentInUsbList(connectionMangerDevId);
                        DeviceData deviceData = getDeviceDataFromDevId(connectionMangerDevId);
                        boolean shouldForceStartIfDisabled = false;
                        switch (currentCapability) {
                            //CACAQ-5804 : Checks if device have wired capability,
                            // If yes the processes wired CP and if no then processes wireless CP
                            case DeviceInformation.DeviceCapability.CAP_CARPLAY:
                                if (!mProjectionProxy.isProjectionEnabled(deviceData)) {
                                    // Call wired projection anyway
                                    shouldForceStartIfDisabled = true;
                                }
                                // Check if the device is present in the connected USB list.
                                if (isDeviceInUsb) {
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_CARPLAY_AUTO;
                                    secondAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO;
                                } else {
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO;
                                    secondAction = DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE;
                                }
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONN_LAST_ACTIVE
                                        + currentCapability);
                                break;

                            case DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY:
                                // Check if the device is present in the connected USB list.
                                if (isDeviceInUsb) {
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_CARPLAY_AUTO;
                                    secondAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO;
                                } else {
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO;
                                    secondAction = DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE;
                                }
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONN_LAST_ACTIVE
                                        + currentCapability);
                                break;

                            case DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO:
                                if (isDeviceInUsb) {
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_AUTO;
                                    secondAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO;
                                    if (!mProjectionProxy.isProjectionEnabled(deviceData)) {
                                        // Call wired projection anyway
                                        shouldForceStartIfDisabled = true;
                                    }
                                } else {
                                    // If last active profile is wired AA and wired
                                    // AA is not available now but wifi AA
                                    // is, but projection setting is disabled, then enable AA in settings and start
                                    // wifi AA projection enable AA in settings
                                    if (deviceData != null && !mProjectionProxy.isProjectionEnabled(deviceData)
                                            && deviceData.getDeviceId() != null
                                            && mProjectionProxy.isWifiAndroidAutoSupported(deviceData)) {
                                        // Enable projection in settings
                                        if (mDeviceManagerAsyncCallImpl != null) {
                                            mDeviceManagerAsyncCallImpl
                                                    .changeProfileEnableStatus(deviceData.getDeviceId(), DeviceConstants
                                                            .PROFILE_ANDROID_AUTO, true, false);
                                        } else {
                                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                                    "requestProjectionLastMode :"
                                                            + " mDeviceManagerAsyncCallImpl is null ");
                                        }
                                    }
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO;
                                    secondAction = DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE;
                                }
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONN_LAST_ACTIVE
                                        + currentCapability);
                                break;

                            case DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO:
                                if (isDeviceInUsb) {
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_AUTO;
                                    secondAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO;
                                } else {
                                    firstAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO;
                                    secondAction = DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE;
                                }
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONN_LAST_ACTIVE
                                        + currentCapability);
                                break;

                            default:
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Case not handled = "
                                        + currentCapability);
                                break;
                        }
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_REQUEST_PROJECTION_LAST_MODE,
                                new Integer[]{connectionMangerDevId, firstAction, secondAction});
                        // CACAQ-15570: If CarPlay was last active but not available currently,
                        // then connect HFP, A2DP for the device
                        if ((DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY.equals(lastActiveCapability)
                                || DeviceInformation.DeviceCapability.CAP_CARPLAY.equals(lastActiveCapability))
                                && DeviceInformation.DeviceCapability.CAP_INVALID.equals(currentCapability)) {
                            checkToWaitForForceCapUpdate(connectionMangerDevId, deviceData);
                        } else if (shouldForceStartIfDisabled) {
                            mConnectionManager.requestProjectionIgnoreEnableStatus(connectionMangerDevId, firstAction,
                                    new ConnectionManagerServiceCallback(
                                            connectionMangerDevId, firstAction, secondAction));
                        } else {
                            if (firstAction == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO) {
                                mConnectionManager.createRequestReason(connectionMangerDevId,
                                        DeviceServiceConstants.RequestReason.AUTO_LAUNCH);
                            }
                            mConnectionManager.requestProjectionByType(connectionMangerDevId, firstAction,
                                    new ConnectionManagerServiceCallback(
                                            connectionMangerDevId, firstAction, secondAction));
                        }
                    } else {
                        // Device is not present in CMS device list. Request not completed.
                        // Clear connection progress value.
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_REQUEST_PROJECTION_LAST_MODE_DEVICE_NOT_IN_CMS,
                                connectionMangerDevId);
                        this.mBluetoothProxy.clearConnectionProgressValue(deviceId, connectionMangerDevId);
                    }
                } catch (NumberFormatException numberFormatException) {
                    TraceLog.exceptionLog(CPM_INV_DEV_ID, numberFormatException);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .CN_POLCY_MANGR_PROJTON_PROFILE_PROFILE_TYPE_NUM_FORMAT_EXCEPTION,
                            "InvalidDeviceId",
                            CPM_INV_DEV_ID + numberFormatException);
                }


            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_RPLM_DEVICE_ID_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_RPLM_MCONNECTION_MANAGER_NULL);
        }
    }

    /**
     * @brief If Lastmode Wifi_CP is not avilable currently, DM should invoke #forceCapUpdate once and wait for update.
     *        If Wifi_CP is available, then it should be connected as per LastMode
     *        sequence. If not, then HFP,A2DP can be connected. Refer CACAQ-15570
     * @param connectionManagerId : Cms Id of device
     * @param deviceData : Instance of DeviceData
     */
    private void checkToWaitForForceCapUpdate(int connectionManagerId, DeviceData deviceData) {
        String params = LOG_PARAM_DEVICE_ID + connectionManagerId + LOG_PARAM_DEVICE_DATA + deviceData;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_TO_WAIT_FOR_FORCE_CAP_UPDATE, params);
        if (deviceData != null && mConnectionManager != null) {
            String deviceId = deviceData.getDeviceId();
            if (DeviceUtility.isProfileEnabled(deviceData, DeviceConstants.PROFILE_CAR_PLAY)) {
                mProjectionProxy.setLastModeWaitingDevice(connectionManagerId);
                mConnectionManager.requestForceCapabilitiesUpdate(deviceId, connectionManagerId, true);
            } else {
                // Clear queue since #onFinish is not invoked
                clearConnectionProgressForDevice(connectionManagerId);
                mBluetoothProxy.addConnectHfpToQueue(deviceId, false);
                mBluetoothProxy.addConnectA2dpToQueue(deviceId, false);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_CHECK_TO_WAIT_FOR_FORCE_CAP_UPDATE, LOG_NULL_DEVICE);
        }
    }

    /**
     * @brief When #forceCapUpdate process is complete, restart LastMode sequence
     * @param deviceId : Cms ID of device
     * @param deviceInfo : Instance of device from CMS
     */
    public void checkAndContinueLastMode(int deviceId, DeviceInformation deviceInfo) {
        String params = LOG_PARAM_DEVICE_ID + deviceId + LOG_PARAM_DEVICE_INFO + deviceInfo;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_AND_CONTINUE_LAST_MODE, params);
        if (mConnectionManager != null
                && mProjectionProxy.getLastModeWaitingDevice() == deviceId) {
            // Clear last mode waiting device
            mProjectionProxy.setLastModeWaitingDevice(DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID);
            if (DeviceUtility.hasCapability(deviceInfo, DeviceConstants.Capability.WIFI_CARPLAY)) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_AND_CONTINUE_LAST_MODE, LOG_RESUME_LAST_MODE);
                // If device got Wifi_CP capability, then Wifi_CP should be started in LastMode sequence
                int firstAction = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO;
                int secondAction = DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE;
                ConnectionManagerServiceCallback callback = new ConnectionManagerServiceCallback(deviceId, firstAction,
                        secondAction);
                mConnectionManager.requestProjectionByType(deviceId, firstAction, callback);
            } else {
                // Clear queue since #onFinish is not invoked
                clearConnectionProgressForDevice(deviceId);
                // If there's still not Wifi_CP capability, then HFP, A2DP should be connected for the device
                DeviceData deviceData = getDeviceDataFromDevId(deviceId);
                if (deviceData != null) {
                    String btAddress = deviceData.getDeviceId();
                    mBluetoothProxy.addConnectHfpToQueue(btAddress, false);
                    mBluetoothProxy.addConnectA2dpToQueue(btAddress, false);
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.CPM_CHECK_AND_CONTINUE_LAST_MODE, LOG_NULL_DEVICE);
                }
            }
        } else {
            // Ignore if the device is not waiting for last mode sequence.
        }
    }

    /**
     * @brief Method used to process projection profile types.
     * @param deviceId : Device address.
     * @param profileType : Profile type.
     * @param finalStatus :  Final status (Connect/Disconnect)
     * @param isProjectionAutoConnection : true if projection auto connection request, else false
     */
    private void processProjectionProfileTypes(String deviceId, int profileType,
                                               @DeviceConstants.ConnectionState int finalStatus,
                                               boolean isProjectionAutoConnection, String connectionRequestType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + CPM_PROFILE_TYPE
                + profileType + "], finalStatus = [" + finalStatus + "], isProjectionAutoConnection = ["
                + isProjectionAutoConnection + "], connectionRequestType = [" + connectionRequestType + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPES_DEVICE,
                deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPES_REQ,
                connectionRequestType);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPES,
                new Integer[]{profileType, finalStatus, isProjectionAutoConnection ? 1 : 0});
        if (mConnectionManager != null) {
            if (isProjectionAutoConnection) {
                //fix related for unwanted HFP disconnection.
                if (isAnyHfpConnected()
                        && !mBluetoothProxy.isProjectionAutoConnectionForSameDevice(deviceId, profileType)) {
                    if (deviceId != null && !deviceId.isEmpty()) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                " isAnyHfpConnected" + isAnyHfpConnected());
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                " Profile -" + profileType);
                        DeviceData deviceData = getDeviceData(deviceId);
                        mBtProfileQueueHandler
                                .removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants
                                        .PROFILE_TYPE_ANDROID_AUTO);
                        mBtProfileQueueHandler
                                .removeAllDevicesToConnectWithProfileFromMap(DeviceServiceConstants
                                        .PROFILE_TYPE_CAR_PLAY);
                        cancelTimer(deviceData, profileType);
                        clearConnectionProgressForDevice(deviceData.getConnectionManagerDevId());
                        processPendingItemsIfAny(profileType, DeviceConstants.ConnectionState
                                .DISCONNECTED, deviceId);
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_ID_NULL);
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_HFP_BT_DEVICE_NULL);
                    }
                } else {
                    requestProjectionAutoConnect(deviceId, profileType, finalStatus);
                }
            } else {
                if (deviceId != null && !deviceId.isEmpty()) {
                    DeviceData deviceData = getDeviceData(deviceId);
                    if (deviceData != null) {
                        int profileStatus = mConnectionManager.getProjectionProfileConnectionStatus(
                                deviceData, profileType);
                        if (profileStatus != finalStatus) {
                            int connectionMangerDevId = deviceData.getConnectionManagerDevId();
                            if (finalStatus == DeviceConstants.ConnectionState.CONNECTED) {
                                DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(
                                        connectionMangerDevId);
                                if (deviceInfo != null) {
                                    // CACAQ-15740 : If Wifi_AA projection request is from MD and
                                    // connectionRequestType is Wireless then handle projection start
                                    if (!(connectionRequestType.equals(DeviceServiceConstants
                                            .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRED)
                                            || connectionRequestType.equals(DeviceServiceConstants
                                            .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRELESS))
                                            || mIsWifiAaProjectionRequestFromMd) {
                                        mConnectionManager.handleProjectionStart(profileType, deviceInfo, true);
                                    } else {
                                        if (connectionRequestType.equals(DeviceServiceConstants
                                                .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRED)) {
                                            //CACDF-66983 : creating clicked callback to show popup
                                            //for failure cases.
                                            mConnectionManager.requestProjection(connectionMangerDevId,
                                                    profileType, finalStatus, mConnectionManager
                                                            .createCallback(connectionMangerDevId,
                                                                    profileType, finalStatus));
                                        } else {
                                            mConnectionManager.requestClickedWifiStartProjection(deviceData,
                                                    profileType,
                                                    deviceInfo.getCapabilities());
                                        }
                                    }
                                } else {
                                    clearConnectionProgressAndProceed(deviceId, profileType);
                                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
                                }
                            } else {
                                mConnectionManager.requestProjection(connectionMangerDevId,
                                        profileType, finalStatus, null);
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                            sLogUtility.warn(DeviceManagerServiceLogIds
                                            .CONN_POLICY_MGR_PROCESS_PROJECTION_PROFILE_TYPE_DEVICE_DATA_NULL);
                            clearConnectionProgressAndProceed(deviceId, profileType);
                        }
                    } else {
                        int integerDeviceId;
                        try {
                            integerDeviceId = Integer.parseInt(deviceId);
                            if (mConnectionManager.getDeviceInfo(integerDeviceId) != null) {
                                int profileStatus = mConnectionManager.getProjectionStatus(integerDeviceId,
                                        DeviceServiceConstants.ConnectionType.USB, profileType);
                                if (profileStatus != finalStatus) {
                                    if (finalStatus == DeviceConstants.ConnectionState.CONNECTED) {
                                        // Remove device from excluded list when starting projection.
                                        deviceData = getDeviceDataFromDevId(integerDeviceId);
                                        if (deviceData != null) {
                                            // CACDF-153130 : Remove device from excluded list
                                            // only when starting projection profiles.
                                            if (!(profileType == DeviceConstants.PROFILE_IPOD
                                                    || profileType == DeviceConstants.PROFILE_MTP)) {
                                                addToExcludedList(deviceData.getDeviceId(), finalStatus);
                                            }
                                        }
                                        DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(
                                                integerDeviceId);
                                        if (deviceInfo != null) {
                                            // CACAQ-15740 : If Wifi_AA projection request is from MD and
                                            // connectionRequestType is Wireless then handle projection start
                                            if (!(connectionRequestType.equals(DeviceServiceConstants
                                                    .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRED)
                                                    || connectionRequestType.equals(DeviceServiceConstants
                                                    .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRELESS))
                                                    || mIsWifiAaProjectionRequestFromMd) {
                                                mConnectionManager.handleProjectionStart(profileType, deviceInfo, true);
                                            } else {
                                                if (connectionRequestType.equals(DeviceServiceConstants
                                                        .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRED)) {
                                                    //CACDF-66983 : creating clicked callback to show popup
                                                    //for failure cases.
                                                    mConnectionManager.requestProjection(integerDeviceId,
                                                            profileType, finalStatus, mConnectionManager
                                                                    .createCallback(integerDeviceId,
                                                                            profileType, finalStatus));
                                                } else {
                                                    mConnectionManager.requestClickedWifiStartProjection(deviceData,
                                                            profileType, deviceInfo.getCapabilities());
                                                }
                                            }
                                        } else {
                                            clearConnectionProgressAndProceed(deviceId, profileType);
                                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
                                        }
                                    } else {
                                        mConnectionManager.requestProjection(integerDeviceId,
                                                profileType, finalStatus, null);
                                    }
                                } else {
                                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                            "profileStatus != finalStatus");
                                    clearConnectionProgressAndProceed(deviceId, profileType);
                                }
                            }
                        } catch (NumberFormatException numberFormatException) {
                            TraceLog.exceptionLog(CPM_INV_DEV_ID, numberFormatException);
                            sLogUtility.error(DeviceManagerServiceLogIds
                                            .CN_POLCY_MANGR_PROJTON_PROFILE_PROFILE_TYPE_NUM_FORMAT_EXCEPTION,
                                    "InvalidDeviceId",
                                    CPM_INV_DEV_ID + numberFormatException);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID + deviceId);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_PROJECTION_PROFILE_PROFILE_TYPE_DEVICE_ID,
                            deviceId, CPM_DEV_ID + deviceId);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPE_CONN_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear the object which keep the details of currently progressing item and then proceed
     *        to next item
     * @param deviceId : device id
     * @param profileType : profile type
     */
    private void clearConnectionProgressAndProceed(String deviceId, int profileType) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CLR_CONN_PROGRESS_TRIGGERED, deviceId);
        if (deviceId != null) {
            DeviceData deviceData = getDeviceData(deviceId);
            if (deviceData == null) {
                // CACDF-32006: Get DeviceData from integer Id if string Id is not available
                int connectionManagerId = Integer.parseInt(deviceId);
                deviceData = getDeviceDataFromDevId(connectionManagerId);
            }
            if (deviceData != null) {
                int devConnectionMangerId = deviceData.getConnectionManagerDevId();
                cancelTimer(deviceData, profileType);
                clearConnectionProgressForDevice(devConnectionMangerId);
                processPendingItemsIfAny(profileType,
                        DeviceConstants.ConnectionState.DISCONNECTED, deviceId);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,  CPM_DEV_ID_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request projection through autoconnection
     * @param deviceId : Device id
     * @param profileType : Profile type
     * @param finalStatus : Connection status
     */
    private void requestProjectionAutoConnect(String deviceId, int profileType, int finalStatus) {
        if (deviceId != null && !deviceId.isEmpty()) {
            DeviceData deviceData = getDeviceData(deviceId);
            if (deviceData != null && mConnectionManager != null) {
                int profileStatus = mConnectionManager.getProjectionProfileConnectionStatus(
                        deviceData, profileType);
                if (profileStatus != finalStatus) {
                    int connectionMangerDevId = deviceData.getConnectionManagerDevId();
                    switch (profileType) {
                        case DeviceConstants.PROFILE_ANDROID_AUTO:
                            // CACSS-12771: Add additional parameters for wireless AndroidAuto connection
                            // AUTO_LAUNCH: For last mode, DEFAULT_REASON: for auto connection
                            // AUTOMATIC_RESTART: if ERROR_PING_TIMEOUT is received while auto connection
                            if (mProjectionProxy.getLastActiveProjectionDevice() == DeviceServiceConstants
                                    .INDEX_MINUS_TWO) {
                                mConnectionManager.createRequestReason(connectionMangerDevId,
                                        DeviceServiceConstants.RequestReason.AUTO_LAUNCH);
                            } else if (mProjectionProxy.getLastActiveProjectionDevice() > DeviceServiceConstants
                                    .DEFAULT_INDEX_ZERO) {
                                mConnectionManager.createRequestReason(connectionMangerDevId,
                                        mConnectionManager.isPingTimeOutErrorReceived()
                                                ? DeviceServiceConstants.RequestReason.AUTOMATIC_RESTART
                                                : DeviceServiceConstants.RequestReason.DEFAULT_REASON);
                                mConnectionManager.setPingTimeOutErrorReceived(false);
                            } else {
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_WIFI_AA_ADDITIONAL_PARAMETERS_NOT_ADDED);
                            }
                            mConnectionManager.requestProjectionByType(connectionMangerDevId,
                                    DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO,
                                    new ConnectionManagerServiceCallbackAutoConnection(connectionMangerDevId,
                                            DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO));
                            break;
                        case DeviceConstants.PROFILE_CAR_PLAY:
                            mConnectionManager.requestProjectionByType(connectionMangerDevId,
                                    DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO,
                                    new ConnectionManagerServiceCallbackAutoConnection(connectionMangerDevId,
                                            DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO));
                            break;
                        case DeviceConstants.PROFILE_CAR_LIFE:
                            mConnectionManager.requestProjectionByType(connectionMangerDevId,
                                    DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_AUTO,
                                    new ConnectionManagerServiceCallbackAutoConnection(connectionMangerDevId,
                                            DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_AUTO));
                            break;
                        case DeviceConstants.PROFILE_IPOD:
                            // Do nothing, currently auto connection is not applicable for IPOD.
                            break;
                        case DeviceConstants.PROFILE_MTP:
                            // Do nothing, currently auto connection is not applicable for MTP.
                            break;
                        default:
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_PROFILE_CASE_NOT_HANDLED);
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Profile already connected");

                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_AUTO_CONNT_DEVICE_DATA_NULL);
            }

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null");
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_PROJECTION_PROFILE_PROFILE_TYPE_DEVICE_ID,
                    deviceId, CPM_DEV_ID + deviceId);
        }
    }

    /**
     * @brief : Method used to check whether user clicked projection enabled or not.
     * @return : Status for the user clicked projection.
     */
    public boolean isUserClickedProjectionEnabled() {
        return mProjectionProxy.isUserClickedProjectionEnabled();
    }

    /**
     * @brief Method used to clear connection progress value.
     * @param deviceId  : Device Id from device data.
     * @param connectionManagerId : connection manager ID.
     */
    public void clearConnectionProgressValue(String deviceId, int connectionManagerId) {
        this.mBluetoothProxy.clearConnectionProgressValue(deviceId, connectionManagerId);
    }

    /**
     * @brief Method used to process pending items if any.
     * @param profile : profile need to process
     * @param status : Status of the profile.
     * @param deviceId : device id for the same.
     */
    public void processPendingItemsIfAny(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null) {
            processPendingItems(profile, status, deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to change the perform connection state change
     * @param deviceId : Device id whose function icon state needs to be changed
     * @param functionType : Function type which needs to connect or disconnect
     * @param functionState : Function icon state, can have values
     *        DeviceConstants.FUNCTION_STATE_CONNECT: User wants to connect to the specific function
     *        DeviceConstants.FUNCTION_STATE_DISCONNECT: User wants to disconnect from the
     *                                             specific function
     * @param isManualChange : Used to identify the connection status whether manual or not
     */
    public void performChangeProfileConnectionState(String deviceId, int functionType,
                                                     int functionState, boolean isManualChange) {
        if (isManualChange) {
            addToExcludedList(deviceId, functionState);
        } else {
            // Do nothing
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device ID : " + deviceId
                + ", Function type : " + functionType + ", Function State : " + functionState
                + ", isManualChange : " + isManualChange);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_PERFORM_CHANGE_PROFILE_CONNECTION_STATE_DEVICEID,
                deviceId,
                "DeviceManager ConPolicyMgr performChangeProfileConnectionState Device ID : " + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_PERFORM_CHANGE_PROFILE_CONNECTION_STATE_ARG_FUNC_TYPE_FUNC_STATE,
                new Integer[]{functionType, functionState},
                "DeviceManager ConPolicyMgr performChangeProfileConnectionState functionType : "
                        + functionType + ", functionState : " + functionState);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_PERFORM_CHANGE_PROFILE_CONNECTION_STATE_IS_MANUAL_CHANGE,
                isManualChange,
                "DM CPM performChangeProfileConnectionState isManualChange : "
                        + isManualChange);


        BluetoothDevice device = this.mBluetoothProxy.getDeviceFromId(deviceId);
        switch (functionType) {
            case DeviceConstants.PROFILE_HFP:
                changePhoneProfileStatus(device, functionState);
                break;

            case DeviceConstants.PROFILE_A2DP:
                changeMediaProfileStatus(device, functionState);
                break;

            case DeviceConstants.PROFILE_CAR_PLAY:
            case DeviceConstants.PROFILE_ANDROID_AUTO:
                changeProjectionProfileStatus(deviceId, functionType, functionState);
                break;

            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Invalid function type");
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PERFORM_CHANGE_CONNECTION_STATE_INVALID_FUNCTION_STATE,
                        "invalidType", "Invalid function type ");
                break;
        }
    }

    /**
     * @brief Method used to add device id to exclusion list
     * @param deviceId : String - Id of the excluded device
     * @param state : Connection state
     */
    @Override
    public void addToExcludedList(String deviceId, int state) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_ADD_TO_EXCLUDED_LIST, state + " - " + deviceId);
        if (state == DeviceConstants.ConnectionState.CONNECTED) {
            mExcludedList.remove(deviceId);
        } else if (state == DeviceConstants.ConnectionState.DISCONNECTED) {
            if (!mExcludedList.contains(deviceId)) {
                mExcludedList.add(deviceId);
            }
        } else {
            //Do nothing.
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, mExcludedList.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to disconnect connected devices and start projection.
     * @param deviceId : DeviceAddress
     * @param functionType : Projection function type
     * @param functionState : Projection function state
     */
    private void handleProjectionStart(String deviceId, int functionType, int functionState) {
        TraceLog.entryLog();
        TraceLog.log("deviceId:" + deviceId + " functionType:" + functionType + " functionState:"
                + functionState);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_DEVICE_ID,
                deviceId, CPM_DEV_ID + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_FUNCTION_TYPE,
                functionType, "functionType : " + functionType);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_FUNCTION_STATE,
                functionState, "functionState : " + functionState);
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null) {
            handleProjectionConnections(deviceId, functionType, functionState);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_DEVICE_DATA,
                    "deviceData", CPM_DEV_DATA + deviceData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handle Projection connections.
     * @param deviceId : Device address.
     * @param functionType : Function Type Carplay, AndroidAuto, Carlife.
     * @param connectionStatus : Connection status. Possible values are
     *                        DeviceConstants.ConnectionState.CONNECT,
     *                        DeviceConstants.ConnectionState.DISCONNECT.
     */
    private void handleProjectionConnections(String deviceId, int functionType, int connectionStatus) {
        TraceLog.entryLog();
        if (deviceId != null) {
            DeviceData deviceData = getDeviceData(deviceId);
            if (deviceData != null) {
                mProjectionProxy.addProjectionToQueue(deviceData, functionType, connectionStatus,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                        false, DeviceServiceConstants.CONST_EMPTY);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CPM_HANDLE_PROJECTION_CONNECTIONS_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceId ");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_CONNECTIONS_DEVICE_ID,
                    deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to change the phone profile status
     * @param device : Device whose function icon state needs to be changed
     * @param functionState : Function icon state, can have values
     *                      DeviceConstants.ConnectionState.CONNECTED: User wants to connect to the
     *                      specific function.DeviceConstants.ConnectionState.DISCONNECTED: User wants
     *                      to disconnect from the specific function.
     */
    private void changePhoneProfileStatus(BluetoothDevice device, int functionState) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_FUNCTION_STATE, functionState);
        if (device != null) {
            if (getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_HFP) != functionState) {
                switch (functionState) {
                    case DeviceConstants.ConnectionState.CONNECTED:
                        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_ACTIVE_PROJECTION_PROFILE,
                                getActiveProjectionProfile());
                        if (getActiveProjectionProfile() != DeviceConstants.PROFILE_CAR_LIFE) {
                            this.mProjectionProxy.stopActiveProjection();
                        } else {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "carlife active");
                        }
                        this.mBluetoothProxy.addConnectHfpToQueue(device.getAddress(), true);
                        //If user manually request a connection, mIsPreviousConnectionLost status should be cleared.
                        this.mBluetoothProxy.clearLastDisconnectionData();
                        break;
                    case DeviceConstants.ConnectionState.DISCONNECTED:
                        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                        this.mBluetoothProxy.addDisconnectHfpToQueue(device.getAddress());
                        break;
                    default:
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_INV_FUN_STATE);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_INVALID,
                                "Invalid");
                        break;
                }
            } else {
                // CACDF-107255 : 3 HFP connected
                // Fix to remove device from requested map.
                if (DeviceConstants.ConnectionState.DISCONNECTED == functionState) {
                    removeDeviceFromHfpMap(device.getAddress());
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_NULL_DEVICE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to change the Media profile status.
     * @param device : Device whose function icon state needs to be changed
     * @param functionState : Function icon state, can have values
     *                     DeviceConstants.ConnectionState.CONNECTED: User wants to connect
     *                     to the specific function. DeviceConstants.ConnectionState.DISCONNECTED:
     *                     User wants to disconnect from the specific function.
     */
    private void changeMediaProfileStatus(BluetoothDevice device, int functionState) {
        TraceLog.entryLog();
        if (device != null) {
            if (getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_A2DP) != functionState) {
                switch (functionState) {
                    case DeviceConstants.ConnectionState.CONNECTED:
                        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                        this.mProjectionProxy.checkAndStopActiveProjection(device);
                        this.mBluetoothProxy.addConnectA2dpToQueue(device.getAddress(), true);
                        this.mBluetoothProxy.addConnectAvrcpToQueue(device.getAddress(), true);
                        break;
                    case DeviceConstants.ConnectionState.DISCONNECTED:
                        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                        this.mBluetoothProxy.addDisconnectA2dpToQueue(device.getAddress());
                        this.mBluetoothProxy.addDisconnectAvrcpToQueue(device.getAddress());
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_INV_FUN_STATE);
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_CHANGE_MEDIA_PROFILE_STATUS_INVALID_FN_STATE,
                                "InvalidFunctionState", CPM_INV_FUN_STATE);
                        break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHANGE_MEDIA_PROFILE_STATUS_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method for change projection profile status.
     * @param deviceId : Device address.
     * @param functionType : Function type which needs to connect or disconnect.
     * @param functionState :  Function icon state, can have values
     *        DeviceConstants.FUNCTION_STATE_CONNECT: User wants to connect to the specific function
     *        DeviceConstants.FUNCTION_STATE_DISCONNECT: User wants to disconnect from the
     *                                             specific function
     */
    private void changeProjectionProfileStatus(String deviceId, int functionType, int functionState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + "], "
                + "functionType = [" + functionType + "], functionState = [" + functionState + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CHANGE_PROJECTION_PROFILE_STATUS_DEVICE_ID, deviceId,
                CPM_DEV_ID_VAL + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CHANGE_PROJECTION_PROFILE_STATUS_FN_TYPE_FN_STATE,
                new Integer[]{functionType, functionState},
                "functionType = [" + functionType + "], functionState = [" + functionState + "]");
        this.mBluetoothProxy.stopAutoConnectionAfterValidation();

        if (functionState == DeviceConstants.ConnectionState.CONNECTED) {
            handleProjectionStart(deviceId, functionType, functionState);
        } else if (functionState == DeviceConstants.ConnectionState.DISCONNECTED) {
            // Do nothing, currently there is nothing to be handled at this state.
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Function state disconnected");
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    CPM_INV_FUN_STATE);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHANGE_PROJECTION_PROFILE_STATUS_INVALID_FN_STATE,
                    CPM_INV_FUN_STATE, CPM_INV_FUN_STATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying device details change
     * @param deviceDetails : Connected device details
     */
    @Override
    public void notifyDeviceDetailsChange(DeviceData deviceDetails) {
        mEventProducer.notifyDeviceDetailsChange(deviceDetails);
    }

    /**
     * @brief Method to get the current audio state of Audio Gateway
     * @param deviceId : Device address
     * @return int : Current audio state of device
     * @throws RemoteException : To catch remote exception
     */
    @NonNull
    public int getAudioState(String deviceId) {
        return this.mBluetoothProxy.getAudioState(deviceId);
    }

    /**
     * @brief Method to transfer the audio from HU to connected phone
     * @param deviceId : Device address
     * @return boolean : True if the operation was success otherwise false
     * @throws RemoteException : To catch remote exception
     */
    public boolean disconnectAudio(String deviceId) {
        return this.mBluetoothProxy.disconnectAudio(deviceId);
    }

    /**
     * @brief MNotify call State to DMM
     * @param isCallActive : isCallActive
     * @throws RemoteException : To catch remote exception
     */
    public void notifyCallStateToDmm(boolean isCallActive) throws RemoteException {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CPM send callstate to DMM" + isCallActive);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_SEND_CALLSTATE_TO_DMM, isCallActive);
        mProjectionProxy.notifyCallStateToDmm(isCallActive);
    }

    /**
     * @brief Method for transfer back the audio from connected phone to HU
     * @param deviceId : Device address
     * @return boolean : True if the operation was success otherwise false
     * @throws RemoteException To catch remote exception
     */
    public boolean connectAudio(String deviceId) {
        return this.mBluetoothProxy.connectAudio(deviceId);
    }

    /**
     * @brief Method used to notify application stop status to HMI
     */
    public void notifyOnAppStop() {
        mEventProducer.notifyOnAppStop();
    }

    /**
     * @brief Returns the head unit device name.
     * @return String : head unit device name.
     */
    public String getHeadUnitDeviceName() {
        return this.mBluetoothProxy.getHeadUnitDeviceName();
    }

    /**
     * @brief Changes device scan mode.
     * @param enable : true : device scan mode is enabled.
     *                false : device scan mode is disabled.
     * @return boolean : if the scan mode was set or not.
     */
    public boolean setScanMode(boolean enable, boolean requestAutoConnection) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "setScanMode: " + enable);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_SCAN_MODE_ENABLE,
                    enable, "setScanMode: " + enable);
            mIsScanMode = enable;
            if (enable) {
                //FRRM-19225: set CP disconnection flag since CP active and user tries pairing
                if (mProjectionProxy != null
                        && getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_PLAY) {
                    mIsCpDisconnectionNeeded = true;
                }
                this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                // CACAQ-9478: Do not stop projection when setting scan mode.
            } else {
                //FRRM-19225: reset CP disconnection flag since pairing is not done
                mIsCpDisconnectionNeeded = false;
                if (requestAutoConnection) {
                    this.mBluetoothProxy.setAutoConnection(false);
                    startAutoConnection(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);
                }
            }
            status = enableScanMode(enable, !requestAutoConnection);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "enableScanMode: " + status);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_SCAN_MODE_STATUS,
                    status, "enableScanMode: " + status);

        } catch (UnsupportedOperationException exception) {
            TraceLog.exceptionLog("UnsupportedOperationException : ", exception);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_SET_SCAN_MODE_UNSUPPROT_PERATION_EXCEPTION,
                    "UnsupportedOperationException",
                    "UnsupportedOperationException : " + exception);
        }

        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Requests to stop the ongoing pairing activity.
     * @exception RemoteException : to catch remote exception.
     */
    public void stopPairing() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_STOP_BT_PAIRING);
        mStopBtPairing = true;
        TraceLog.log(DeviceServiceConstants.TAG, "Last Paired- "
                + mDevice.getName());
        //Fix for CACDF-47397
        if (sPairedDeviceListMap.containsKey(mDevice.getAddress())) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DELETE_DEVICE_FRM_STOP_PAIRING);
            deleteDevice(mDevice);
            enableScanMode(false, false);
            startAutoConnection(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Returns the list of paired device list.
     * @return HashMap&lt;String, DeviceData&gt; : List of paired device
     * @exception RemoteException : to catch remote exception.
     */
    @NonNull
    public HashMap<String, DeviceData> getAllDeviceList() {
        TraceLog.entryLog();
        TraceLog.log(DeviceServiceConstants.TAG, "Paired device list - " + sPairedDeviceListMap);
        // Get devices with bluetooth address.
        HashMap<String, DeviceData> devicesMapWithBtAddress = new HashMap<>();
        for (DeviceData deviceData : sPairedDeviceListMap.values()) {
            if (deviceData != null) {
                String bluetoothAddress = deviceData.getBluetoothAddress();
                String projectionCap = deviceData.getProjectionCapabilities();
                if ((bluetoothAddress != null && !bluetoothAddress.isEmpty())
                        || DeviceUtility.isWiredAaCpAvailable(projectionCap)) {
                    devicesMapWithBtAddress.put(deviceData.getDeviceId(), deviceData);
                }
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_HASH_MAP_PAIRED_DEVICE_LIST_SIZE,
                    sPairedDeviceListMap.size());
        TraceLog.exitLog();
        return devicesMapWithBtAddress;
    }


    /**
     * @brief This method will check if a device has Bt support or not\
     * @param deviceId : Device id of the device to be checked
     * @return boolean : true - if device has bt support else return false
     */
    private boolean checkDeviceBtSupport(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHECK_DEVICE_BT_SUPPORT_DEVICE, deviceId);
        boolean btSupport = mDeviceListManager
                .getSupportedProfiles(deviceId).contains(DeviceConstants.PROFILE_A2DP)
                || mDeviceListManager
                .getSupportedProfiles(deviceId).contains(DeviceConstants.PROFILE_AVRCP)
                || mDeviceListManager
                .getSupportedProfiles(deviceId).contains(DeviceConstants.PROFILE_HFP);
        TraceLog.exitLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHECK_DEVICE_BT_SUPPORT, btSupport);
        return btSupport;
    }

    /**
     * @brief Changes device scan mode.
     * @param enable : true : device scan mode is enabled.
     *                false : device scan mode is disabled.
     * @return boolean : if the scan mode was set or not.
     */
    private boolean enableScanMode(boolean enable, boolean avoidAutoConnection) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_CPM_ENABLE_SCAN_MODE_STATUS, enable);
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_CPM_ENABLE_SCAN_MODE_AVOID_AUTO_CONN, avoidAutoConnection);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "enable status" + enable + "avoidAutoConnection " + avoidAutoConnection);

        if (enable) {
            mDevice = null;
            mStopBtPairing = false;
        } else {
             //Do nothing
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "enableScanMode: mIsScanMode - " + mIsScanMode);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_ENABLE_SCAN_MODE_IS_SCANMODE,
                mIsScanMode, "enableScanMode: mIsScanMode - " + mIsScanMode);
        int scanMode = enable ? (BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE)
                : BluetoothAdapter.SCAN_MODE_NONE;
        BluetoothReflectionsHandler bluetoothReflectionsHandler = new BluetoothReflectionsHandler(this);
        boolean status = false;
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_CPM_ENABLE_SCAN_DISCOVERY_POPUP_STATUS, mDiscoveryPopupStatus);
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                "Discovery popup status" + mDiscoveryPopupStatus);
        if ((mDiscoveryPopupStatus == DeviceServiceConstants.DISPLAY_STATUS_REMAIN
                || mDiscoveryPopupStatus == DeviceServiceConstants.DISPLAY_STATUS_SHOW)
                && scanMode == BluetoothAdapter.SCAN_MODE_NONE) {
            // Reg CACDF-18929: Do not disable scan mode when pairing popup is showing
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Discovery popup is show or remain");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_CPM_ENABLE_SCAN_MODE_SCAN_MODE_NONE_OR_POPUP);

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "enableScanMode scan_mode_value :: " + scanMode);
            status = bluetoothReflectionsHandler.enableScanMode(scanMode);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "status_value :: " + status);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_ENABLE_SCAN_MODE_STATUS,
                    "scanmode:" + scanMode, "status:" + status);
            if (scanMode == BluetoothAdapter.SCAN_MODE_NONE) {
                mIsScanMode = false;
                //FRRM-19225: reset CP disconnection flag since scan mode is set as false
                mIsCpDisconnectionNeeded = false;
                //CACDF-97226 Addition condition added to avoid the unwanted autoconnection trigger.
                if (!avoidAutoConnection && mAutoConnectionTimer == null) {
                    this.mBluetoothProxy.setAutoConnection(false);
                    startAutoConnection(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);
                }
            }

            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "enableScanMode call to bluetoothReflectionsHandler");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_CPM_ENABLE_SCAN_MODE_CALL);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief :  Method to set discovery mode
     * @param discoveryStatus : Boolean discoveryStatus
     * @return true on success, false on error
     */
    public boolean setDiscoveryMode(boolean discoveryStatus) {
        mIsDiscoveryModeActive = discoveryStatus;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "mIsDiscoveryModeActive : " + mIsDiscoveryModeActive);
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CPM_SET_DISCOVERY_MODE_STATUS, mIsDiscoveryModeActive);
        // CACDF-64213 : Stop auto connection while in BT search (Device Inquiry) screen.
        if (mIsDiscoveryModeActive) {
            this.mBluetoothProxy.stopAutoConnectionAfterValidation();
        } else {
            startAutoConnection(DeviceConstants.PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);
        }
        return this.mBluetoothProxy.setDiscoveryMode(discoveryStatus);
    }

    /**
     * @brief Method used to handle ACL disconnection.
     */
    public void handleActionAclDisconnected() {
        if (mDeviceListManager != null) {
            int maxIgnitionId = mDeviceListManager.getMaxIgnitionId();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "ACTION_ACL_DISCONNECTED MAX:" + maxIgnitionId);

            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_ACL_DISCONNECT_IGN_ID,
                    maxIgnitionId);
            mDisconnectionCount++;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "ACTION_ACL_DISCONNECTED mDisconnectionCount : "
                            + mDisconnectionCount);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_ACL_DISCONNECT_IGN_COUNTER,
                    mDisconnectionCount, "mDisconnectionCount -"
                            + mDisconnectionCount);
            mDeviceListManager.updateDisconnectionCount(maxIgnitionId,
                    mDisconnectionCount);
        }
    }

    /**
     * @brief Method used to handle UUID state
     * @param bluetoothDevice : device
     */
    public void handleActionUuid(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        mIsActionUuidReceived = true;
        mIsUuidsPresent = mBluetoothProxy.checkIfUuidsPresent(bluetoothDevice);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mIsBonding :  "
                + mIsBonding + "isUuidsPresent: " + mIsUuidsPresent);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_DEVICE_ACTION_CHANGES_ACT_UUID_IS_BONDING,
                "mIsBonding: " + mIsBonding + "isUuidsPresent: " + mIsUuidsPresent);
        if (mIsUuidsPresent) {
            mBluetoothProxy.cancelStartBondedUuidTimer();
        }
        if (!mIsBonding && bluetoothDevice != null) {
            mBluetoothProxy.cancelPairingSuccessTimer(bluetoothDevice.getAddress());
            updateSupportedProfiles(bluetoothDevice);
            updateProfileStateOnSupportConfirmed(bluetoothDevice);
            // Check HFP connection status and connect, if pairing was started from HU
            mBluetoothProxy.checkAndConnectHfpAfterPairing(bluetoothDevice.getAddress());
            mBluetoothProxy.unsetCurrentBondingDevice(bluetoothDevice.getAddress());
            if (mConnectionManager != null) {
                mConnectionManager.notifyDevicePaired(bluetoothDevice);
            } else {
                updatePairSuccessStatus(bluetoothDevice);
                sLogUtility.warn(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_BROADCAST_RECIVER_CONN_MGR_NULL);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
            }
            // Notify HFP support to DMM
            mProjectionProxy.notifyBtSupportToDmm(bluetoothDevice.getAddress());
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To update and notify if the Profile is supported.
     * @param device : Bluetooth device for getting bluetooth paired device details.
     */
    private void updateProfileStateOnSupportConfirmed(BluetoothDevice device) {
        if (device != null) {
            String deviceId = device.getAddress();
            DeviceData deviceData = getDeviceData(deviceId);
            if (deviceData != null && deviceData.getSupportingProfiles() != null) {
                List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
                if (!supportingProfiles.isEmpty()) {
                    if (supportingProfiles.contains(DeviceConstants.PROFILE_HFP)
                            && this.mBluetoothProxy.isDeviceProfileConnected(deviceId, DeviceConstants.PROFILE_HFP)) {
                        onPhoneProfileStatusChanged(DeviceConstants
                                .PROFILE_HFP, DeviceConstants.ConnectionState.CONNECTED, device, false);
                        updateActivePhone(deviceId, DeviceConstants.PROFILE_HFP, DeviceConstants
                                .ConnectionState.CONNECTED);
                        setLastActiveState(deviceId, DeviceConstants.PROFILE_HFP, DeviceConstants
                                .ConnectionState.CONNECTED);
                    }
                    if (supportingProfiles.contains(DeviceConstants.PROFILE_HFP)
                            && this.mBluetoothProxy.isDeviceProfileConnected(deviceId, DeviceConstants.PROFILE_PBAP)) {

                        onPhoneProfileStatusChanged(DeviceConstants
                                .PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED, device, false);
                    }
                    if (supportingProfiles.contains(DeviceConstants.PROFILE_A2DP)
                            && this.mBluetoothProxy.isDeviceProfileConnected(deviceId, DeviceConstants.PROFILE_A2DP)) {
                        onBtsaProfileStatusChanged(DeviceConstants.PROFILE_A2DP, DeviceConstants
                                .ConnectionState.CONNECTED, device, false);
                        setLastActiveState(deviceId, DeviceConstants.PROFILE_A2DP,
                                DeviceConstants.ConnectionState.CONNECTED);
                        if (supportingProfiles.contains(DeviceConstants.PROFILE_A2DP)
                                && this.mBluetoothProxy.isDeviceProfileConnected(
                                        deviceId, DeviceConstants.PROFILE_AVRCP)) {
                            onBtsaProfileStatusChanged(DeviceConstants.PROFILE_AVRCP,
                                    DeviceConstants.ConnectionState.CONNECTED, device, false);
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "supporting profile "
                            + "is empty");
                }
            }
        }
    }

    /**
     * @brief Method used to handle bond state changed
     * @param intent : intent
     * @param bluetoothDevice : device
     */
    public void handleActionBondStateChanged(Intent intent, BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        int bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, DeviceServiceConstants.RESET);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mLastRemovedDeviceId = [" + mLastRemovedDeviceId + "]");
        String btAddress = bluetoothDevice.getAddress();
        String params = "bondState=" + bondState + ", device=" + btAddress;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_ACTION_BOND_STATE_CHANGED, params);
        if (isProjectionActive(btAddress)
                && getActiveProjectionProfile() != DeviceConstants.PROFILE_CAR_LIFE
                && (mLastRemovedDeviceId == null
                || !mLastRemovedDeviceId.equals(btAddress))) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "pair status blocked for projection device");
            // CACDF-88670: If mIsBonding was not cleared after previous bonding event, it should be cleared when
            // BOND_BONDING is received by projection's background pairing sequence so that UUID processing will not
            // blocked for the current pairing device.
            if (bondState == BluetoothDevice.BOND_BONDING && mIsBonding) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_ACTION_BOND_STATE_CHANGED_M_IS_BONDING_CLEARED);
                mIsBonding = false;
            }
            //method to identify Iphone or Android based on vendor Id
            // CACDF-156353 : sdpSearch should be called only for BOND_BONDED status
            if (bondState == BluetoothDevice.BOND_BONDED) {
                mBluetoothProxy.sdpSearch(bluetoothDevice);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "pair status proceeded for "
                    + "non projection device");
            pairStatus(bondState, bluetoothDevice, intent);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bondState  : " + bondState);
        if (bondState == BluetoothDevice.BOND_BONDED) {
            this.mBluetoothProxy.checkIfOobSetDevice(bluetoothDevice);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sends the pairing status to HMI.
     * @param state : current paring status.
     * @param device : Bluetooth device for getting bluetooth paired device name.
     */
    public void pairStatus(int state, BluetoothDevice device, Intent intent) {
        TraceLog.entryLog();
        String deviceName = DeviceServiceConstants.CONST_EMPTY;
        String deviceId = DeviceServiceConstants.CONST_EMPTY;
        if (device != null) {
            deviceName = (device.getName() == null
                    || DeviceServiceConstants.CONST_EMPTY.equals(device.getName()))
                    ? DeviceServiceConstants.DEFAULT_BLUETOOTH_DEVICE_NAME : device.getName();
            deviceId = device.getAddress();
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PairingStatus  : "
                + state + "  device name   :  " + deviceName);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_STATUS_PAIRING_STATUS,
                state,
                "DevConnMgrService ConnPolicyMgr pairStatus pairingStatus : " + state);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_STATUS_DEVICE_NAME,
                deviceName,
                "DevConnMgrService ConnPolicyMgr pairStatus DeviceName : " + deviceName);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        deviceData.setBluetoothAddress(deviceId);
        deviceData.setDeviceName(deviceName);
        switch (state) {
            case BluetoothDevice.BOND_BONDED:
                /**
                 * CACAQ-10805: Show Max.Paired device popup(PU0064)if a new device is paired
                 * when max. device is paired.
                 */
                mIsPairingFailureRequired = true;
                String leastUsedDevice = getLeastUsedDevice();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_least_used_device"
                        + leastUsedDevice);
                // leastUsedDevice will be null if max. paired device count not reached
                // CACDF-71372: Ignore if DeviceId is already present in Paired device list.
                if (leastUsedDevice != null && !sPairedDeviceListMap.containsKey(deviceId)) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_REMOVE_LEAST_USED_DEVICE, leastUsedDevice);
                    DeviceData leastUsedDeviceData = getDeviceData(leastUsedDevice);
                    String leastUsedDeviceName = leastUsedDeviceData.getDeviceName();
                    String leastUsedDeviceId = leastUsedDeviceData.getDeviceId();
                    sendMaxPairedDevicePopup(leastUsedDeviceName, leastUsedDeviceId, deviceId, false);
                } else {
                    bondStateBondBonded(device, deviceData, deviceId);
                }
                // CACDF-155211 : Notify pairing success status to PhoneHMI
                // if ACTION_UUID not received from platform even after 20 sec.
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_BOND_BONDED_ACTION_UUID, "IsActionUuidReceived: "
                        + mIsActionUuidReceived + "mIsUuidsPresent: " + mIsUuidsPresent);
                if (!mIsActionUuidReceived) {
                    mBluetoothProxy.startPairingSuccessTimer(device);
                }
                /*CACDF-156582 : Perform SDP search if UUID not received or UUID doesn't contains any info.
                from platform even after 6 seconds from BOND_BONDED status*/
                if (!mIsUuidsPresent) {
                    mBluetoothProxy.startBondedUuidTimer(device);
                }
                break;
            case BluetoothDevice.BOND_NONE:
                //CACDF-148641 : Fix for device deleted upon re-authentication
                if (!mBluetoothProxy.checkIfDeletionRequired(deviceId)) {
                    mBluetoothProxy.setReAuthenticateIntent(intent);
                    mBluetoothProxy.setReAuthenticateDeviceData(deviceData);
                    mBluetoothProxy.setReAuthenticateDeviceId(deviceId);
                    mBluetoothProxy.setReAuthenticateDevice(device);
                    mBluetoothProxy.startReauthenticationTimer();
                    break;
                }
                mBluetoothProxy.cancelStartBondedUuidTimer();
                mBluetoothProxy.cancelPairingSuccessTimer(deviceId);
                executeForStateBondNone(device, deviceData, deviceId, intent);
                break;
            case BluetoothDevice.BOND_BONDING:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "not removing device from db "
                        + deviceId);
                mIsPairingFailureRequired = true;
                mIsBonding = true;
                //CACDF-48795 - Fix for pairing progress cancel timer issue.
                mCurrentBondingDeviceForNormalPairing = deviceId;
                mIsActionUuidReceived = false;
                mIsUuidsPresent = false;
                notifyPairingStatus(DeviceConstants.IN_PROGRESS, deviceData);
                break;

            default:
                mIsBonding = false;
                //CACDF-48795 - Fix for pairing progress cancel timer issue.
                mCurrentBondingDeviceForNormalPairing = DeviceServiceConstants.CONST_EMPTY;
                mIsActionUuidReceived = false;
                mIsUuidsPresent = false;
                startAutoConnection(DeviceConstants.PROFILE_HFP,
                        DeviceConstants.ConnectionState.DISCONNECTED);
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "CPM pairStatus:Invalid Value");
                break;
        }


        TraceLog.exitLog();
    }

    /**
     * @brief Method used to execute the operations when BOND_NONE received from AOSP
     * @param device : device whose NOND_NONE received
     * @param deviceData : DeviceData of the device whose NOND_NONE received
     * @param deviceId : Device Address of the device whose NOND_NONE received
     * @param intent : intent
     */
    public void executeForStateBondNone(BluetoothDevice device, DeviceData deviceData, String deviceId, Intent intent) {
        TraceLog.entryLog();
        //CACDF-72877 : Pairing not happened due to auto-connection.
        this.mBluetoothProxy.setPairingProgressStatus(false);
        this.mBluetoothProxy.removeConnectionStatusFromAllProfiles(device);
        //Cancel Bonding timer
        if (device != null) {
            this.mBluetoothProxy.cancelTimer(device);
        }
        actionStateBondNone(deviceData, intent);
        handleHfpStateChange(device, DeviceConstants.ConnectionState.DISCONNECTED);
        handlePbapStateChange(device, DeviceConstants.ConnectionState.DISCONNECTED);
        handleA2dpStateChange(device, DeviceConstants.ConnectionState.DISCONNECTED);
        handleAvrcpStateChange(device, DeviceConstants.ConnectionState.DISCONNECTED);
        deleteDeviceAndNotify(deviceId, false);
        mIsBonding = false;
        //CACDF-48795 - Fix for pairing progress cancel timer issue.
        mCurrentBondingDeviceForNormalPairing = DeviceServiceConstants.CONST_EMPTY;
        mIsActionUuidReceived = false;
        mIsUuidsPresent = false;
        if ((deviceId.equals(mLastRemovedDeviceId) || !isIntermediateProcessInProgress())
                && !this.mBluetoothProxy.isAutoConnection() && !deviceId.equals(mCurrentBondingDevice)) {
            this.mBluetoothProxy.setAutoConnection(false);
            startAutoConnection(DeviceConstants.PROFILE_HFP,
                    DeviceConstants.ConnectionState.DISCONNECTED);
        }
        mBluetoothProxy.unsetCurrentBondingDevice(deviceId);

        // Fix for CACDF-93559
        // Check and delete , if any item is pending
        if (mCurrentDeletedDevice != null && mCurrentDeletedDevice.equals(deviceId)) {
            mCurrentDeletedDevice = null;
            processPendingDeletion();
        }
        //Remove device from pending list.
        if (mPendingDeletionList.contains(deviceId)) {
            mPendingDeletionList.remove(deviceId);
        }

        setLastRemovedDeviceId(null);
        mLastPairRequestedId = null;
        updateActivePhone(deviceData.getDeviceId(), DeviceConstants.PROFILE_HFP,
                DeviceConstants.ConnectionState.DISCONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to hand:le pairing request
     * @param intent : intent
     * @param bluetoothDevice : device
     */
    public void handleActionPairingRequest(Intent intent, BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        if (bluetoothDevice != null) {
            String connectionProgress = mBluetoothProxy.getConnectionProgress();
            boolean isUserRequested = mBluetoothProxy.getIsUserRequest(connectionProgress);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_IS_USER_REQUEST, isUserRequested);
            if (!this.mBluetoothProxy.isAutoConnection() || isProjectionActive(bluetoothDevice
                    .getAddress()) || mBluetoothProxy
                    .isConnectionRequestedForSameDevice(bluetoothDevice.getAddress())) {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_SCAN_MODE, mIsScanMode);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_USER_RQST, isUserRequested);
                /*DM needs to reset user re-authenticate device and Timer when pair request notified
                for the same device since DM should not block the subsequent BOND_NONE status from platform*/
                if (bluetoothDevice.getAddress().equals(mBtProfileQueueHandler.getUserReauthenticateDevice())) {
                    mBtProfileQueueHandler.setUserReauthenticateDevice(null);
                    mBluetoothProxy.cancelReauthenticationTimer();
                }
                //CACDF-52256 - Fix for SSP pairing popup not shown in HU.
                if (mIsScanMode || isUserRequested) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "proceeding pair device");
                    //FRRM-19225 : if 5Ghz/wired CP active and user performs pairing and
                    // when pair request received from platform, stop active CP
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "CP disconnect needed" + mIsCpDisconnectionNeeded);
                    if (mIsCpDisconnectionNeeded) {
                        mProjectionProxy.stopActiveProjection();
                    }
                    pairDevice(intent, bluetoothDevice);
                    mLastPairRequestedId = bluetoothDevice.getAddress();
                } else if (isProjectionActive(bluetoothDevice.getAddress())) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE
                            + bluetoothDevice.getAddress() + " has active projection. Pair request to HMI "
                            + "blocked");
                    if (mConnectionManager != null) {
                        int pairCode = intent.getIntExtra(BluetoothDevice.EXTRA_PAIRING_KEY,
                                DeviceServiceConstants.DEFAULT_VALUE);
                        mConnectionManager.notifyPairingRequest(bluetoothDevice.getAddress(),
                                String.valueOf(pairCode));
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManager "
                                + "is" + " " + "null");
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mIsScanMode is false,"
                            + "ignoring pairing request");
                }

            } else {
                //CACDF-81857 - Fix for failed CTS Verifier test for Bluetooth Secure Test
                if (!this.mBluetoothProxy.isCtsOnTop(mContext)) {
                    //CACDF-52256 - Need to cancel bonding if unwanted SSP request received.
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_BOND_FOR_UNWNTD_SSP_REQST,
                            bluetoothDevice.getAddress());
                    mBluetoothProxy.cancelBond(bluetoothDevice.getAddress());
                }
            }
            //To cancel legacy pairing.
            this.mBluetoothProxy.cancelLegacyPairing(intent, bluetoothDevice);
            //Cancel the timer
            this.mBluetoothProxy.cancelTimer(bluetoothDevice);
            TraceLog.exitLog();
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Bluetooth device null");
        }

    }

    /**
     * @brief This function used to update the pairing success status when ConnectionManager
     *         class is not available/created.
     * @param bluetoothDevice : Contains the bluetooth device details.
     */
    private void updatePairSuccessStatus(@Nullable BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        if (bluetoothDevice != null) {
            notifyPairingSuccessStatus(bluetoothDevice.getAddress(),
                    DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "bluetoothDevice is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_UPDATE_PAIR_SUCESSFUL_STATUS_BT_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle projection start request from HMI/Service
     * @param connectionManagerId : DeviceId of device
     * @param profileType : Profile type of projection
     */
    public void handleStartProjectionWithId(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_START_PROJECTION_WITH_ID,
                new Integer[]{connectionManagerId, profileType});
        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
        if (mDeviceInfotainmentStateManager != null) {
            if (mDeviceInfotainmentStateManager.isSystemSleepOrStandby()) {
                // Projection requests blocked while system in SLEEP/STANDBY state.
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "projection request blocked while system in "
                        + "SLEEP/STANDBY state");
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CPM_START_PROJECTION_WITH_ID_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY,
                        connectionManagerId);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONNECTION_MANAGER_ID
                        + connectionManagerId + "]");
            } else {
                // Projection request handled while system not in SLEEP/STANDBY state.
                String profileName = DeviceUtility.getProfileTypeId(profileType);
                mBtProfileQueueHandler.processCancelProjectRequest(profileName, String.valueOf(connectionManagerId));
                addConnectionRequestToQueue(String.valueOf(connectionManagerId), profileName,
                        DeviceConstants.ConnectionState.CONNECTED, false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                        DeviceServiceConstants.STRING_EMPTY);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_INFOTAINMENT_STATE_MGR_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function used to handle the Bluetooth adapter action changes.
     * @param intent : Contains the Intent object
     */
    public void handleBluetoothAdapterActionChanges(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            String action = intent.getAction();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "onReceiveBtState: " + action);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_BROADCAST_ON_RECEIVE_BT_STATE, action,
                    "onReceiveBtState: " + action);
            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                int bluetoothState = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE,
                        DeviceServiceConstants.CONST_BLUETOOTH_STATUS_DEFAULT);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "onReceive: bluetooth state value - " + bluetoothState);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_DEVICE_BROADCAST_ON_RECEIVE_BLUETOOTH_STATE,
                        bluetoothState, "onReceive: bluetooth state value - " + bluetoothState);
                if (bluetoothState == BluetoothAdapter.STATE_ON) {
                    //Condition added as part of the ticket CACDF-96966.
                    if (this.mBluetoothProxy.isBtOnInFw()) {
                        //CACDF-141395:After HU starts, it does not connect to Android Auto device automatically
                        if (!isAllProxiesObtained()) {
                            //CACDF-151665 : Get profile proxy only if all proxies are not obtained.
                            this.mBluetoothProxy.getProfileProxyWhenBtOn();
                        }
                        mDeviceListFetched = false;
                        this.mBluetoothProxy.setBtOnStatus(true);
                        initializeDeviceManager();
                        this.mBluetoothProxy.updateHfpProfilesCurrentStatus();
                        this.mBluetoothProxy.updatePbapProfilesCurrentStatus();
                        this.mBluetoothProxy.updateA2dpProfilesCurrentStatus();
                        this.mBluetoothProxy.updateAvrcpProfilesCurrentStatus();
                        checkUsbConnectionStatusProjection();
                    }
                }  else if (bluetoothState == BluetoothAdapter.STATE_OFF) {
                    //CACDF-141395:After HU starts, it does not connect to Android Auto device automatically
                    this.mBluetoothProxy.closeProfileProxy();
                    mDeviceListFetched = false;
                    mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
                    this.mBluetoothProxy.setBtOnStatus(false);
                    if (mDeviceInfotainmentStateManager != null) {
                        //No Change
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_INFOTAINMENT_STATE_MGR_IS_NULL);
                    }
                    this.mBluetoothProxy.stopAutoConnection();
                    cancelAutoConnectionTimer();
                    mIsA2dpProxyObtained = false;
                    mIsHfpProxyObtained = false;
                    mIsAutoConnectNeeded = false;
                    mIsPbapProxyObtained = false;
                    mIsAutoConnectBtDeviceNeedToStart = false;
                    this.mBluetoothProxy.clearConnectionProgress();
                    this.mBluetoothProxy.updateHfpProfilesCurrentStatus();
                    this.mBluetoothProxy.updatePbapProfilesCurrentStatus();
                    this.mBluetoothProxy.updateA2dpProfilesCurrentStatus();
                    this.mBluetoothProxy.updateAvrcpProfilesCurrentStatus();
                    //CACDF-112222 : clear DM requested HFP connection list to handle
                    // HFP connection status for next ignition cycle
                    this.mBluetoothProxy.clearHfpConnectionMapTriggeredFromDm();
                    clearExcludedList();
                    //CACDF-160349 : Fix to reset bonding variable and start auto-connection after STR
                    mIsBonding = false;
                    //Related to CACDF-24136
                    if (mConnectionManager != null) {
                        mConnectionManager.clearProjectionRequestedList();
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "mDeviceInfotainmentStateManager is null");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_HANDLE_BLUETOOTH_ADAPTER_CHANGES_CONNECTION_MANAGER_NULL,
                                "mDeviceInfotainmentStateManager is null");
                    }
                    mIsECallIsInProgress = false;
                    mBluetoothProxy.clearLastActiveProjectionDetails();
                } else {
                    mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
                    this.mBluetoothProxy.setBtOnStatus(false);
                    mDeviceListFetched = false;
                    if (mDeviceInfotainmentStateManager != null) {
                        //No Change
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_INFOTAINMENT_STATE_MGR_IS_NULL);
                    }
                    this.mBluetoothProxy.stopAutoConnection();
                    cancelAutoConnectionTimer();
                    mIsAutoConnectNeeded = false;
                    this.mBluetoothProxy.clearConnectionProgress();
                    clearExcludedList();
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Intent is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_HANDLE_BT_ADAPTER_ACTION_CHANGES_INTENT_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear Excluded list
     */
    public void clearExcludedList() {
        TraceLog.entryLog();
        if (!mExcludedList.isEmpty()) {
            mExcludedList.clear();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Clear : mExcludedList");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_CLEAR_EXCLUDED_LIST, "mExcludedList is cleared");

        } else {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_CLEAR_EXCLUDED_LIST_EMPTY, "mExcludedList is Empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for stop Projection.
     * @param deviceData : Device information.
     * @param profileType : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE
     */
    public void stopProjection(DeviceData deviceData, int profileType) {
        mProjectionProxy.stopProjection(deviceData, profileType);
    }

    /**
     * @brief Method for performing start Projection.
     * @param devData : Device information.
     * @param profileType : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE.
     * @throws RemoteException : To catch RemoteException.
     */
    public void performStartProjection(DeviceData devData, int profileType) {
        TraceLog.entryLog();
        // Set the deviceData.shouldLaunchProjection value in DM same as HMI
        updateShouldStartProjection(devData);
        if (mConnectionManager != null && devData != null && profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
            DeviceData deviceData = getDeviceData(devData.getDeviceId());
            //CACDF-29679 - Handle device Id mismatch issue after device merge
            if (deviceData == null) {
                deviceData = mProjectionProxy.checkForDeviceMerge(devData);
            }
            if (deviceData != null) {
                this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                int projectionConnectionStatus = mConnectionManager.getProjectionProfileConnectionStatus(deviceData,
                        profileType);
                int connectionManagerId = deviceData.getConnectionManagerDevId();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projectionConnectionStatus = "
                        + projectionConnectionStatus);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PERFORM_START_PROJECTION_CONN_STATUS,
                        new Integer[]{connectionManagerId, projectionConnectionStatus});

                if (projectionConnectionStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    // Projection active in device. Stopping projection
                    if (deviceData.getDeviceId() != null) {
                        addToExcludedList(deviceData.getDeviceId(), DeviceConstants.ConnectionState.DISCONNECTED);
                    }
                    stopProjection(devData, profileType);
                } else {
                    // Projection not active. Request to start projection
                    DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(
                            deviceData.getConnectionManagerDevId());
                    if (deviceInfo != null) {
                        Set<String> capabilities = deviceInfo.getCapabilities();
                        if (capabilities != null) {
                            String profileName = DeviceUtility.getProfileTypeId(profileType);
                            String deviceId = String.valueOf(connectionManagerId);
                            if (deviceId == null || deviceId.isEmpty()) {
                                deviceId = deviceData.getDeviceId();
                            }
                            mBtProfileQueueHandler.processCancelProjectRequest(profileName, deviceId);
                            boolean isStopProjectionRequired = mProjectionProxy.isStopProjectionRequired();
                            if (!(isStopProjectionRequired)
                                    && !(mBtProfileQueueHandler.isProjectionProcessingInQueue())) {
                                TraceLog.log(DeviceServiceConstants.TAG,
                                        "No projection auto connection is processing. "
                                                + "requesting user clicked projection ");
                                if (capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)
                                        || capabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {
                                    mProjectionProxy.addProjectionToQueue(deviceData, profileType,
                                            DeviceConstants.ConnectionState.CONNECTED,
                                            DeviceServiceConstants.ConnectionRequestType
                                                    .REQUEST_TYPE_USER_SELECTION_WIRELESS,
                                            false, DeviceServiceConstants.CONST_EMPTY);
                                } else {
                                    String portType = getDevicePortType(connectionManagerId);
                                    //If usb port type is REAR/UNKNOWN and profile is carplay
                                    //Then projection is not needed to be requested
                                    if (profileType == DeviceConstants.PROFILE_CAR_PLAY
                                            && (DeviceServiceConstants.USB_TYPE_REAR.equals(portType)
                                            || DeviceServiceConstants.USB_TYPE_UNKNOWN.equals(portType))) {
                                        IConnectionManagementServiceCallback callBack =
                                                mConnectionManager.createCallback(connectionManagerId,
                                                profileType, Constants.FAILURE_STATUS);
                                        try {

                                            callBack.onFinish(Constants.FAILURE_STATUS);
                                            sLogUtility.info(DeviceManagerServiceLogIds
                                                    .CPM_CP_FAILURE);
                                        } catch (RemoteException e) {
                                            TraceLog.exceptionLog("Exception", e);
                                            sLogUtility.warn(DeviceManagerServiceLogIds
                                                            .CPM_ON_CALL_BACK_EXCEPTION,
                                                    "Exception" + e.getMessage());
                                        }
                                    } else {
                                        mProjectionProxy.addProjectionToQueue(deviceData, profileType,
                                                DeviceConstants.ConnectionState.CONNECTED,
                                                DeviceServiceConstants.ConnectionRequestType
                                                        .REQUEST_TYPE_USER_SELECTION_WIRED,
                                                false, DeviceServiceConstants.CONST_EMPTY);
                                    }
                                }
                            } else {
                                if (isStopProjectionRequired) {
                                    this.mProjectionProxy.stopActiveProjection();
                                }
                                TraceLog.log(DeviceServiceConstants.TAG, "projection auto "
                                        + "connection is processing currently"
                                        + "requesting user clicked projection ");
                                mProjectionProxy.setUserRequestedProjection(
                                        new UserClickProjection(deviceData, profileType, DeviceServiceConstants
                                                .ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRELESS));
                            }
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "capabilities is null");
                        }
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null and ProfileType : "
                    + profileType);
            sLogUtility.warn(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PERFORM_START_PROJECTION_PROFILE_TYPE,
                    profileType, "deviceData :" + devData + "ProfileType : " + profileType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to accept pairing request from Connection Management Service.
     * @param device : Instance of BluetoothDevice
     * @throws RemoteException : throws RemoteException
     */
    public void acceptPairingRequest(BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device.getAddress = ["
                    + device.getAddress() + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_ACCEPT_PAIRING_REQUEST,
                    device.getAddress());
            device.setPairingConfirmation(true);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "device is null");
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
        return this.mBluetoothProxy.setBluetoothOobInfo(name, mac, linkKey, linkKeyType);
    }

    /**
     * @brief Method used to get paired device List
     * @return list: paired device list
     * @throws RemoteException : throws RemoteException
     */
    @NonNull
    public List<DeviceData> getPairedDeviceList() {
        TraceLog.entryLog();
        TraceLog.log(DeviceServiceConstants.TAG, "Paired device list - " + sPairedDeviceListMap);
        List<DeviceData> pairedDeviceList = new ArrayList<>();
        for (DeviceData deviceData : sPairedDeviceListMap.values()) {
            if (deviceData != null) {
                // CACAQ-15531: Devices without BT address should be listed in HMI if it has wired projection cap
                if ((deviceData.getBluetoothAddress() != null && !deviceData.getBluetoothAddress().isEmpty())
                        || DeviceUtility.isWiredAaCpAvailable(deviceData.getProjectionCapabilities())) {
                    pairedDeviceList.add(deviceData);
                }
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_PAIRED_DEVICE_LIST_MAP_SIZE,
                sPairedDeviceListMap.size());
        TraceLog.exitLog();
        return pairedDeviceList;
    }

    /**
     * @brief Method to cancel bond with a device
     */
    public void cancelBond() {
        TraceLog.entryLog();
        this.mBluetoothProxy.cancelBond(mCurrentBondingDeviceForNormalPairing);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to createBond with a device
     * @param deviceId : Device address
     * @return false on immediate error, true if bonding will begin
     * @throws RemoteException remoteException will be thrown
     */
    public boolean createBond(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this.mBluetoothProxy.createBond(deviceId);
    }

    /**
     * @brief : Method to get supported device list
     * @param profileType : profile type
     * @return list: list of supported device
     */
    public List<DeviceData> geSupportedDeviceList(int profileType) {
        TraceLog.entryLog();
        List<DeviceData> supportedDeviceList = new ArrayList<>();
        for (Map.Entry<String, DeviceData> dataEntry : sPairedDeviceListMap.entrySet()) {
            DeviceData deviceData = sPairedDeviceListMap.getDeviceData(dataEntry.getKey());
            if (deviceData != null  && deviceData.getSupportingProfiles().contains(profileType)) {
                supportedDeviceList.add(deviceData);
            }
        }
        TraceLog.exitLog();
        return supportedDeviceList;
    }

    /**
     * @brief : Method to get current state for btsnoop logging.
     * @return If returned value is true, Enable(ON) for HCI comamnd log.
     *         If Argument is false, Disable(OFF) for HCI comamnd log.
     */
    public boolean getHciCommandLog() {
        TraceLog.entryLog();
        String isHciLogEnable = INITIAL_STRING_VALUE;
        Class property = null;
        try {
            property = Class.forName(DeviceServiceConstants.CLASS_SYSTEM_PROPERTY);
            Method method = property.getDeclaredMethod(DeviceServiceConstants.GET, String.class, String.class);
            isHciLogEnable = (String) method.invoke(property, DeviceServiceConstants.PROPERTY_PACKAGE,
                    Boolean.toString(DeviceConstants.FALSE));
        } catch (NoSuchMethodException | ClassNotFoundException | InvocationTargetException
                | IllegalAccessException exception) {
            TraceLog.exceptionLog(DeviceServiceConstants.TAG, exception);
        }
        TraceLog.exitLog();
        return Boolean.parseBoolean(isHciLogEnable);
    }

    /**
     * @brief : Method to set HCI command for Enable/Disable btsnoop logging
     * @param isEnable :  Enabled/Disable Bluetooth HCI Log
     */
    public void setHciCommandLog(boolean isEnable) {
        TraceLog.entryLog();
        Class property = null;
        try {
            property = Class.forName(DeviceServiceConstants.CLASS_SYSTEM_PROPERTY);
            Method method = property.getDeclaredMethod(DeviceServiceConstants.SET, String.class, String.class);
            method.invoke(property, DeviceServiceConstants.PROPERTY_PACKAGE, Boolean.toString(isEnable));
        } catch (NoSuchMethodException | ClassNotFoundException | InvocationTargetException
                | IllegalAccessException exception) {
            TraceLog.exceptionLog(DeviceServiceConstants.TAG, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when Call transfer popup yes is pressed
     * @param deviceId : Device id
     * @param profile : Profile for projection
     * @throws RemoteException : throws {@link RemoteException}
     */
    public void onCallTransferPopupWaitPressed(int deviceId, int profile) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + CPM_VAL_PROFILE + profile
                + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_ON_CALL_TRANSFER_POPUP_WAIT_PROFILE_DEVICE_ID,
                new Integer[]{profile, deviceId}, CPM_PROFILE + profile + "]"
                        + ",deviceId = [" + deviceId + "]");
        if (mPhoneServiceInterface != null) {
            CallWaitListener callWaitListener = new CallWaitListener(this, deviceId, profile);
            mPhoneServiceInterface.registerCallWaitListener(callWaitListener);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mPhoneServiceInterface is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_ON_CALL_TRANSFER_POPUP_WAIT_PRESSED_PS_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when Projection switch popup yes is pressed
     * @param connectionManagerId : Device id
     * @param profile : Profile for projection
     * @throws RemoteException : throws {@link RemoteException}
     */
    public void onProjectionSwitchPopupYesPressed(int connectionManagerId, int profile) {
        mProjectionProxy.onProjectionSwitchPopupYesPressed(connectionManagerId, profile);
    }

    /**
     * @brief Method used to get Device information.
     * @param deviceId : Device address.
     * @return int : Return the Usb port number.
     */
    public int getDevicePortNumber(int deviceId) {
        TraceLog.entryLog();
        int portNumber = DeviceServiceConstants.UsbPortNumber.INVALID_PORT;
        if (mConnectionManager != null) {
            portNumber = mConnectionManager.getDevicePortNumber(deviceId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
        return portNumber;
    }

    /**
     * @brief Method used to get Device information.
     * @param deviceId : Device address.
     * @return String : Return the Usb port type.
     */
    public String getDevicePortType(int deviceId) {
        TraceLog.entryLog();
        String portType = DeviceServiceConstants.USB_TYPE_INVALID;
        if (mConnectionManager != null) {
            portType = mConnectionManager.getDevicePortType(deviceId);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
        return portType;
    }

    /**
     * @brief Method to reset the auto connection.
     */
    public void performResetAutoConnection() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_RESET_AUTO_CONNECTION);
        //Reset autoconnection is performed only when device list is more than one(Fix-CACDF-78355)
        List<String> sortedDeviceList = getSortedDeviceList();
        // CACDF-89391: Do not reset user initiated connection requests
        if (sortedDeviceList != null && sortedDeviceList.size() > PhoneConstants.DEFAULT_VALUE_ONE
                && !mBluetoothProxy.isUserRequestedConnection()) {
            this.mBluetoothProxy.checkBtConnectingStatus();
            this.mBluetoothProxy.stopAutoConnectionFromHmi();
            autoConnectBtDevices();
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_RESET_AUTO_CONNECTION_IGNORED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Contains the pairing status.
     * @throws RemoteException : throws RemoteException
     */
    public void setDevicePairStatus(boolean isPairing) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isPairing : " + isPairing);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_PAIR_STATUS, isPairing,
                "isPairing : " + isPairing);
        mIsPairing = isPairing;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for check  Dnd  Enable/Disable status for a given device id.
     * @param deviceId : represents the device id.
     * @return boolean :  return dnd status.
     * @throws RemoteException : throws RemoteException
     */
    public boolean getDndStatus(String deviceId) {
        boolean status = false;
        if (deviceId != null && (sPairedDeviceListMap != null && !sPairedDeviceListMap.isEmpty()
                && sPairedDeviceListMap.containsKey(deviceId))) {
            DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
            if (deviceData != null) {
                status = deviceData.getDndStatus();
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_DND_STATUS_DEVICE_DATA_NULL);
            }

        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_DND_STATUS, status);
        return status;
    }

    /**
     * @brief : Method to check if any projection is active or not
     * @return : true if projection active
     */
    public boolean isAnyProjectionDeviceActive() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return isAnyProjectionActive();
    }

    /**
     * @brief Method to get device discovery popup display status.
     * @param displayStatus : display status.
     */
    public void setDiscoveryPopupDisplayStatus(int displayStatus) {
        TraceLog.entryLog();
        mDiscoveryPopupStatus = displayStatus;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Discover popup status"
                    + mDiscoveryPopupStatus);
        boolean popupStatus = mDiscoveryPopupStatus == DeviceServiceConstants.DISPLAY_STATUS_DISPOSE;
        enableScanMode(!popupStatus, false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify DM when user pressed on the NO button of switch projection popup.
     */
    public void onProjectionSwitchPopupNoPressed() throws RemoteException {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_SWITCH_POPUP_NO_PRESSED);
        mProjectionProxy.showMirrorHmi();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide projection screen
     * @return int : Active projection profile.
     */
    public int getActiveProjectionProfile() {
        return mProjectionProxy.getActiveProjectionProfile();
    }

    /**
     *  @brief To get phone number of requested device
     *  @param deviceId : Device id of requested device
     *  @return string : Phone number of requested device
     */
    public String getOwnPhoneNumber(String deviceId) {
        return this.mBluetoothProxy.getOwnPhoneNumber(deviceId);
    }

    /**
     * @brief Invoked when WiFi of a MD is turned on
     * @param deviceId : ID of device
     */
    public void onWifiTurnedOn(int deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onWifiTurnedOn deviceId = [" + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_ON_WIFI_TURNED_ON,
                new Integer[]{deviceId, mProjectionProxy.getLastActiveProjectionDevice()});
        if (deviceId == mProjectionProxy.getLastActiveProjectionDevice()) {
            // Wifi ON device is target for next projection auto connection.
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_ON_WIFI_TURNED_ON_AUTO_CONNECTION_RESUMED);
            cancelAutoConnectionTimer();
            boolean autoConnectEligibility = checkAutoConnectionEligibility();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "onWifiTurnedOn autoConnectEligibility " + autoConnectEligibility);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_AUTO_CONNECT_ELIGIBILITY_STATUS,
                    "onWifiTurnedOn autoConnectEligibility " + autoConnectEligibility);
            if (autoConnectEligibility) {
                // Since deviceId is equal to mLastActiveProjectionDevice, next auto connection target is
                // deviceId's wireless projection.
                autoConnectBtDevices();
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_ON_WIFI_TURNED_ON_AUTO_CONNECTION_NOT_RESUMED);
            }
        } else {
            // Wifi ON device is not target for next projection auto connection.
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_ON_WIFI_TURNED_ON_NOT_TARGET_DEVICE_OR_TIMER_NOT_RUNNING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Cancel Auto connection timer
     */
    private void cancelAutoConnectionTimer() {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_AUTO_CONNECTION_TIMER);
        if (mAutoConnectionTimer != null) {
            mAutoConnectionTimer.cancel();
            mAutoConnectionTimer = null;
        } else {
            // No timer is active
        }
    }

    /**
     * @brief Method to check eligibility of autoconnection of device
     * @return boolean : true if autoconnection eligible. false otherwise
     */
    private boolean checkAutoConnectionEligibility() {
        //fix for CACDF-58100 - AVP does not connect automatically after recovering from low voltage
        //During Projection session,BTSA can be autoconnected.
        boolean isMaximumHfpConnected = isMaximumHfpConnected();
        boolean isMaximumBtsaConnected = isMaximumBtsaConnected();
        boolean isPendingQueueItems = mBtProfileQueueHandler.isPendingQueueItems();
        boolean isPairingProgressStatus = this.mBluetoothProxy.getPairingProgressStatus();

        boolean isEligible = !(isMaximumHfpConnected && isMaximumBtsaConnected)
                && !isPendingQueueItems && !mIsScanMode && !mIsBonding
                && !mIsPairing && !mIsDiscoveryModeActive
                && !isPairingProgressStatus;

        Integer[] params = {
            isMaximumHfpConnected ? INTEGER_TRUE : INTEGER_FALSE,
            isMaximumBtsaConnected ? INTEGER_TRUE : INTEGER_FALSE,
            isPendingQueueItems ? INTEGER_TRUE : INTEGER_FALSE,
            mIsScanMode ? INTEGER_TRUE : INTEGER_FALSE,
            mIsBonding ? INTEGER_TRUE : INTEGER_FALSE,
            mIsPairing ? INTEGER_TRUE : INTEGER_FALSE,
            mIsDiscoveryModeActive ? INTEGER_TRUE : INTEGER_FALSE,
            isPairingProgressStatus ? INTEGER_TRUE : INTEGER_FALSE,
            isEligible ? INTEGER_TRUE : INTEGER_FALSE,
        };
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_AUTO_CONNECTION_ELIGIBILITY, params);
        return isEligible;
    }


    /**
     * @brief Method to show or hide projection screen
     * @param show : status to show or hide projection screen
     */
    public void showOrHideProjectionScreen(boolean show) {
        mProjectionProxy.showOrHideProjectionScreen(show);
    }

    /**
     * @breif Method to show projection
     * @param projectionLastMode : projection last mode.
     */
    public void showProjection(int projectionLastMode) {
        mProjectionProxy.showProjection(projectionLastMode);
    }

    /**
     * @brief Method used to get if projection request ongoing or not.
     * @param deviceId : Device id
     * @return boolean : Returns true if projection request ongoing else false
     */
    public boolean isProjectionRequestOngoingForDevice(String deviceId) {
        return mProjectionProxy.isProjectionRequestOngoingForDevice(deviceId);
    }

    /**
     * @brief Method used to get if projection ongoing or active on any device..
     * @return boolean : Returns true if projection request ongoing or active else false
     */
    public boolean isProjectionActiveOrRequestOngoingForAnyDevice() {
        return mProjectionProxy.isProjectionActiveOrRequestOngoingForAnyDevice();
    }

    /**
     * @brief Method for get available wired projection devices.
     * @return List&lt;DeviceData&gt; : List of device details. If wired projection devices
     *                            are not available it will return empty list.
     * @throws RemoteException : throws RemoteException
     */
    public List<DeviceData> getAvailableWiredProjectionDevices() {
        TraceLog.entryLog();
        List<DeviceData> wiredProjectionDevices = getDevicesByConnectionType(DeviceServiceConstants
                .ConnectionType.USB);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "available wired projection devices : " + wiredProjectionDevices);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_GET_AVAILABLE_WIRED_PROJECTION_DEVICES_SIZE,
                wiredProjectionDevices.size(), "available wired projection devices : " + wiredProjectionDevices);
        TraceLog.exitLog();
        return wiredProjectionDevices;
    }

    /**
     * @brief Method for get available wireless projection devices.
     * @return List&lt;DeviceData&gt; : Wireless projection device list. If projection devices
     *                            are not in the range it will return empty list.
     * @throws RemoteException : throws RemoteException
     */
    public List<DeviceData> getAvailableWirelessProjectionDevices() {
        TraceLog.entryLog();

        List<DeviceData> wirelessDevices = getDevicesByConnectionType(DeviceServiceConstants.ConnectionType.BLUETOOTH);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "available wireless projection devices: " + wirelessDevices);
        sLogUtility.info(
                DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_AVAILABLE_WIRELESS_PROJECTION_DEVICES_SIZE,
                wirelessDevices.size());
        return wirelessDevices;
    }

    /**
     * @brief Method for check Projection is Active or not.
     * @param deviceId : Device Mac address.
     * @return boolean : If Projection connection status is Active it will return true
     *                   otherwise false.
     * @throws RemoteException : throws RemoteException
     */
    public boolean isProjectionActive(String deviceId) {
        return mProjectionProxy.isProjectionActive(deviceId);
    }

    /**
     * @brief Method to check if same profile is processing in the Queue
     * @param  deviceId : device ID
     */
    @Override
    public boolean isSameProfileProcessingInQueue(String deviceId) {
        return this.mBtProfileQueueHandler.isSameProfileProcessingInQueue(deviceId);
    }

    /**
     * @brief Method used check if the device is present in HFP connected Map.
     * @param deviceId : device id of the device
     * @return boolean: status value used to check whether the device is present in Hfp map.
     *                   true if device present in map else return false.
     */
    @Override
    public boolean isDevicePresentInHfpConnectedMap(String deviceId) {
        return this.mBluetoothProxy.isDevicePresentInHfpConnectedMap(deviceId);
    }

    /**
     * @brief Method used to remove device from HFP connected Map.
     * @param deviceId : device address
     */
    @Override
    public void removeDeviceFromHfpMap(String deviceId) {
        this.mBluetoothProxy.removeDeviceFromHfpMap(deviceId);
    }

    /**
     * @brief Method used to check and return the device details from connection request MAP.
     * @param profile : Device Connection profile.
     * @param deviceId : DeviceId of the device.
     * @return String : device details.
     */
    @Override
    public String getContainsConnectionRequestKey(int profile, String deviceId) {
        return this.mBluetoothProxy.getContainsConnectionRequestKey(profile, deviceId);
    }

    /**
     * @brief Method used to get device list based on the connection type.
     * @param connectionType : Device connection type either bluetooth or USB.
     * @return List&lt;DeviceData&gt; : Device list.
     */
    private List<DeviceData> getDevicesByConnectionType(int connectionType) {
        TraceLog.entryLog();
        List<DeviceData> devicesList = new ArrayList<>();
        List<DeviceInformation> cmsDeviceList = new ArrayList<>();
        if (mConnectionManager != null) {
            if (connectionType == DeviceServiceConstants.ConnectionType.BLUETOOTH) {
                cmsDeviceList = mConnectionManager.getWirelessDevices();
            } else if (connectionType == DeviceServiceConstants.ConnectionType.USB) {
                cmsDeviceList = mConnectionManager.getUsbConnectedDevices();
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "invalid connection type");
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GETDEVBYCONNTYPE_INVALID_CONN_TYPE,
                        "Invalid conn type : " + connectionType,
                        "DevConnMgrService ConnPolicyMgr getDevicesByConnectionType invalid connection type");
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDevicesByConnectionType "
                    + cmsDeviceList);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_DEVICES_LIST,
                    cmsDeviceList.toString(),
                    "DevConnMgrService ConnPolicyMgr getDevicesByConnectionType devicesList : "
                            + cmsDeviceList.toString());
            if (!cmsDeviceList.isEmpty() && !sPairedDeviceListMap.isEmpty()) {

                for (DeviceInformation deviceInformation : cmsDeviceList) {
                    int connectionManagerDevId = deviceInformation.getId();
                    DeviceData deviceData = getDeviceDataFromDevId(connectionManagerDevId);
                    if (deviceData != null) {
                        devicesList.add(deviceData);
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_DEVICE_DATA_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cmsDeviceList : "
                        + cmsDeviceList + "PairedDeviceList :" + sPairedDeviceListMap);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_PAIRED_DEVICE_LIST_MAP_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_CONN_MGR_NULL);
        }
        TraceLog.exitLog();
        return devicesList;
    }

    /**
     * @brief Method used to update projection capabilities.
     * @param deviceData : Instance of DeviceData.
     * @param capabilities : List of device capabilities.
     * @param connectionType : Connection type of device.
     *                        Values include DeviceConstants.ConnectionType.USB,
     *                        DeviceConstants.ConnectionType.BLUETOOTH.
     */
    public void updateProjectionCapabilities(DeviceData deviceData, Set<String> capabilities, int connectionType) {
        mProjectionProxy.updateProjectionCapabilities(deviceData, capabilities, connectionType);
    }

    /**
     * @brief Function used to get the DeviceData from the Device list Map.
     * @param device : instance of BluetoothDevice
     * @return deviceData : Instance of DeviceData.
     */
    private DeviceData getDeviceDataFromDeviceListMap(BluetoothDevice device) {
        TraceLog.entryLog();
        DeviceData deviceData = null;
        if (device != null) {
            deviceData = sPairedDeviceListMap.getDeviceData(device.getAddress());
            if (deviceData != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData not null ");
                deviceData.setDeviceName(device.getName());
                String cmsDeviceName;
                if (mConnectionManager != null) {
                    int connectionManagerId = deviceData.getConnectionManagerDevId();
                    cmsDeviceName = mConnectionManager.getCmsDeviceName(connectionManagerId);
                    if (device.getName() == null && cmsDeviceName != null && !cmsDeviceName.isEmpty()) {
                        deviceData.setDeviceName(cmsDeviceName);
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device = ["
                                + device + "], cmsDeviceName = [" + cmsDeviceName + "]");
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                }
                deviceData.setDeviceId(device.getAddress());
                deviceData.setBluetoothAddress(device.getAddress());
                sPairedDeviceListMap.put(device.getAddress(), deviceData);
                this.mBluetoothProxy.addBluetoothDevice(device.getAddress(), device); // Is it proven to be Bluetooth?
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_DATA
                        + deviceData.toString());
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_CONN_POLICY_MGR_GETDEVDATAFROMDEVLISTMAP_DEV_DATA,
                        "ConnPolicyMgr getDeviceDataFromDeviceListMap DeviceData : " + deviceData.toString());
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DIV_DATA_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_GETDEVDATAFROMDEVLISTMAP_DEVICE_DATA_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_GETDEVDATAFROMDEVLISTMAP_BT_DEVICE_NULL);
        }

        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief Function used to get the DeviceData from the Device list Map.
     * @param deviceId : DeviceId of a connected device
     * @return deviceData : Instance of DeviceData.
     */
    @Override
    public DeviceData getDeviceData(String deviceId) {
        TraceLog.entryLog();
        DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief Method to perform set custom auto reply message
     * @throws RemoteException : To catch remote exception
     */
    public void performSetCustomAutoReplyMessage(DeviceData deviceData) {
        TraceLog.entryLog();
        if (!sPairedDeviceListMap.isEmpty() && deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData:" + deviceData);
            DeviceData deviceDataFromMap = sPairedDeviceListMap.getDeviceData(deviceData.getDeviceId());
            if (deviceDataFromMap != null) {
                // To store dnd custom message in DB
                mDeviceListManager.setDndCustomAutoReplyMessage(deviceData.getDeviceId(),
                        deviceData.getCustomAutoReplyMessage());
                // To Set custom dnd message
                deviceDataFromMap.setCustomAutoReplyMessage(deviceData.getCustomAutoReplyMessage());
                // To set Default dnd message
                deviceDataFromMap.setDefaultAutoReplyMessage(deviceData.getDefaultAutoReplyMessage());
                sPairedDeviceListMap.put(deviceData.getDeviceId(), deviceDataFromMap);
                notifyDeviceDataWhenChanged(deviceDataFromMap);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device Data : Null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_CARM_DEVICE_DATA_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_PDL_MAP
                    + sPairedDeviceListMap + CPM_DEV_ID);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_CARM_DEVICE_ID_OR_SPAIRED_DEVICE_LIST_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform set / remove favorite for a particular device.
     * @param favoriteIndex : Index to represent the favorite 1/favorite 2 /etc.
     * @param deviceId : Device id of the particular device.
     * @exception RemoteException : To catch remote exception
     */
    public void performSetDeviceFavorite(int favoriteIndex, String deviceId) {
        if (mDeviceListManager != null) {
            mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "DeviceListManager is null ");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_DEVICE_FAVOURITE_DEVICE_LIST_MANANGER_NULL);
        }
    }

    /**
     * @brief Method to perform replace connected device during pairing or function icon press.
     * @param deviceIdToDisconnect : Device id which needs to be disconnected
     * @param deviceIdToConnect : Device id which needs to be connected
     * @param profile : Device Connection profile.
     * @exception RemoteException : To catch remote exception
     */
    public void performReplaceDevice(String deviceIdToDisconnect, String deviceIdToConnect, int profile) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profile : " + profile);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERF_REPLACE_DEV_ARG_PROFILE,
                profile);
        addToExcludedList(deviceIdToConnect, DeviceConstants.ConnectionState.CONNECTED);
        switch (profile) {
            case DeviceConstants.PROFILE_HFP:
                handlePbapConnect(deviceIdToConnect);
                replaceHfpConnectedDevice(deviceIdToDisconnect, deviceIdToConnect);
                this.mBluetoothProxy.clearLastDisconnectionData();
                break;
            case DeviceConstants.PROFILE_A2DP:
                this.mBluetoothProxy.replaceA2dpConnectedDevice(deviceIdToDisconnect, deviceIdToConnect);
                break;
            case DeviceConstants.PROFILE_ANDROID_AUTO:
            case DeviceConstants.PROFILE_CAR_PLAY:
            case DeviceConstants.PROFILE_CAR_LIFE:
                break;
            default:
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Invalid profile type");
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERF_REPLACE_DEV_INVALID_PROF_TYPE,
                        "DevConnMgrService ConnPolicyMgr performReplaceDevice invalid profile type");
                break;
        }
    }

    /**
     * @breif Method to invoke PBAP connection on device replacement.
     * @param deviceId : represents the device id.
     */
    private void handlePbapConnect(String deviceId) {
        if (deviceId != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CON_POLICY_MNGR_HANDLE_PBAP_CONNECT, deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds.CON_POLICY_MNGR_AUTO_DOWNLOAD_STATE, mAutoDownload);
            int pbapStatus = getConnectionStatus(deviceId, DeviceConstants.PROFILE_PBAP);
            if (mAutoDownload || this.mBluetoothProxy.isPbapDownloading()) {
                if (pbapStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    updateProfileStatus(DeviceConstants.PROFILE_PBAP, DeviceConstants.ConnectionState.CONNECTED,
                            deviceId);
                    this.mBluetoothProxy.setPbapDownloadStatus(false);
                } else {
                    this.mBluetoothProxy.addConnectPbapToQueue(deviceId, false);
                }
            } else {
                this.mBluetoothProxy.addDisconnectPbapToQueue(deviceId);
            }
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CON_POLICY_MNGR_HANDLE_PBAP_CONNECT_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Implementation for getSortedDeviceList
     * @return HashMap&lt;String, DeviceData&gt; - HashMap with device id and DeviceData
     */
    public List<String> getSortedDeviceList() {
        TraceLog.entryLog();
        List<String> allDeviceList = new ArrayList<>();
        if (mDeviceListManager != null) {
            allDeviceList = mDeviceListManager.getSortedDeviceList();
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, CPM_DEVICE_LIST_MANAGER_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_GET_SORTED_DEVICE_LIST_DEVICE_LIST_MANANGER_IS_NULL);
        }
        TraceLog.log(DeviceServiceConstants.TAG, "Sorted device list - "
                + allDeviceList);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_SORTED_DEVICE_LIST,
                allDeviceList.toString());
        TraceLog.exitLog();
        return allDeviceList;
    }

    /**
     * @brief Method to perform set ActivePhone
     * @param deviceId : Device address
     * @throws RemoteException : To catch remote exception
     */
    public void performSetActivePhone(String deviceId) {
        if (deviceId != null) {
            mUserSetPhone = deviceId;
            notifyActivePhoneChanged();
        }
    }

    /**
     * @brief Function used to get Active phone.
     * @return String : Device Address.
     */
    private String getCallAvailablePhone() {
        TraceLog.entryLog();
        String callAvailableDevice = DeviceServiceConstants.STRING_EMPTY;

        List<CallData> callDataList = getCurrentCallList();
        if (callDataList != null && callDataList.size() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
            for (CallData callData : callDataList) {
                int status = callData.getCallStatus();
                if (status == CallData.CALL_STATE_DIALING) {
                    callAvailableDevice = callData.getDeviceId();
                    break;
                }
            }
            if (callAvailableDevice.equals(DeviceServiceConstants.STRING_EMPTY)) {
                for (CallData callData : callDataList) {
                    int status = callData.getCallStatus();
                    if (status == CallData.CALL_STATE_ACTIVE
                            || status == CallData.CALL_STATE_HOLD) {
                        callAvailableDevice = callData.getDeviceId();
                        break;
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "callDataList : " + callDataList);
        }

        return callAvailableDevice;
    }

    /**
     * @brief Method to perform set ActivePhone
     * @throws RemoteException : To catch remote exception
     */
    public void notifyActivePhoneChanged() {
        String activePhone = getActivePhone();
        if (activePhone != null && !activePhone.equals(mLastNotifiedActivePhone)) {
            mLastNotifiedActivePhone = activePhone;
            mEventProducer.notifyActivePhoneChanged(activePhone);
        }
    }

    /**
     * @brief Method to get Device Information List
     * @return String : Device Address
     */
    public List<DeviceInformation> getDeviceInformationList() {
        return new ArrayList<>(mDeviceInformationList);
    }

    /**
     * @brief Method to get Active Phone
     * @return String : Device Address
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public String getActivePhone() {
        TraceLog.entryLog();

        String activePhone = getCallAvailablePhone();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getCallAvailablePhone device id : " + activePhone);

        if (DeviceServiceConstants.STRING_EMPTY.equals(activePhone)) {
            activePhone = mUserSetPhone;
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "mUserSetPhone phone device id : " + activePhone);

        if (DeviceServiceConstants.STRING_EMPTY.equals(activePhone)) {
            if (mFavoriteDeviceList != null && !mFavoriteDeviceList.isEmpty()) {
                List<DeviceData> connectedDeviceDataList = getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
                List<String> connectedDeviceList = new ArrayList<>();
                for (DeviceData deviceData : connectedDeviceDataList) {
                    connectedDeviceList.add(deviceData.getDeviceId());
                }

                for (String favId : mFavoriteDeviceList) {
                    if (connectedDeviceList.contains(favId)) {
                        activePhone = favId;
                        break;
                    }
                }
            }
        }

        if (DeviceServiceConstants.STRING_EMPTY.equals(activePhone)) {
            activePhone = mLastConnectedPhone;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_ACTIVE_PHONE,
                activePhone,
                "DevConnMgrService ConnPolicyMgr getActivePhone Active phone device id : "
                        + activePhone);
        TraceLog.exitLog();
        return activePhone;
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean : true if btsa supported devices present else false
     */
    public boolean getBtsaSupport() {
        List<DeviceData> pairedDeviceList = getPairedDeviceList();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Paired_device_Size"
                + pairedDeviceList.size());
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PAIRED_DEVICE_SIZE, pairedDeviceList.size());
        boolean btsaSupported = false;
        for (DeviceData deviceData : pairedDeviceList) {
            if (deviceData != null && deviceData.getSupportingProfiles()
                    .contains(DeviceConstants.PROFILE_A2DP)) {
                btsaSupported = true;
                break;
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isBtsaSupported" + btsaSupported);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_BTSA_SUPPORTED, btsaSupported);
        return btsaSupported;
    }

    /**
     * @brief Function to disconnect device from a profile
     * @param deviceId : Device Address
     * @param profile : Profile type
     */
    @Override
    public void disconnectDevice(String deviceId, int profile) {
        if (mDeviceManagerAsyncCallImpl != null) {
            mDeviceManagerAsyncCallImpl.disconnectDevice(deviceId, profile);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "disconnectDevice :"
                    + " mDeviceManagerAsyncCallImpl is null ");
        }
    }

    /**
     * @brief Function to perform disconnect device from a profile
     * @param deviceId : Device Address
     * @param profile : Profile type
     */
    public void performDisconnectDevice(String deviceId, int profile) {
        this.mBluetoothProxy.performDisconnectDevice(deviceId, profile);
    }

    /**
     * @brief Method for getting the favorite List.
     * @return List : Represents the list of favorite device ids.
     * @throws RemoteException : To catch remote exception
     */
    public List<String> getFavoriteList() {
        TraceLog.entryLog();
        List<String> favoriteList = mDeviceListManager.getFavoriteList();
        TraceLog.exitLog();
        return favoriteList;
    }

    /**
     * @brief Function used to get Bluetooth device from device id
     * @param deviceId : Bluetooth device ID
     * @return BluetoothDevice : Instance of BluetoothDevice
     */
    public BluetoothDevice getBluetoothDeviceFromId(String deviceId) {
        return this.mBluetoothProxy.getBluetoothDeviceFromId(deviceId);
    }

    /**
     * @brief This method returns the total number of disconnections.
     * @return byte[]:
     *         Index 0 - Bluetooth Disconnections Counter : during current IgnitionON
     *         (Counter (1byte))
     *         Index 1 - Bluetooth Disconnections Counter : during previous IgnitionON
     *         (Counter (1byte))
     *         Index 2 - Bluetooth Disconnections Counter : during the 2nd previous IgnitionON
     *         (Counter (1byte))
     *         Index 3 - Bluetooth Disconnections Counter :during the 3rd previous IgnitionON
     *         (Counter (1byte))
     */
    public byte[] getTotalNumberOfDisconnections() {
        TraceLog.entryLog();
        byte[] totalDisconnectionArray = null;
        if (mDeviceListManager != null) {
            int[] disconnectionArray = mDeviceListManager.getDisconnectionCountFromDb();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "disconnectionArray: "
                    + disconnectionArray);
            totalDisconnectionArray = new byte[DeviceServiceConstants.ROW_LIMIT_TABLE];
            if (disconnectionArray != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "disconnectionArray: "
                        + Arrays.toString(disconnectionArray));
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_TOTAL_NUM_DISCONNECTIONS_ARRAY,
                        Arrays.toString(disconnectionArray),
                        "DevConnMgrService ConnPolicyMgr getActivePhone Active phone device id : "
                                + Arrays.toString(disconnectionArray));
                // CACDF-7494 read  value from DB is converted to byte array
                int index = DeviceConstants.DEFAULT_INITIALIZE_VALUE;
                for (int arrayValue : disconnectionArray) {
                    totalDisconnectionArray[index] = (byte) arrayValue;
                    index++;
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "disconnectionArray is null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_GET_TOTAL_NUM_DISCONNECTIONS_ARRAY_IS_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_LIST_MANAGER_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_GET_TOTAL_NUM_DISCONNECTIONS_DEVICE_LIST_MGR_IS_NULL);
        }
        TraceLog.exitLog();
        return totalDisconnectionArray;
    }

    /**
     * @brief This method returns the last pairing status.
     * @return int : Last pairing status
     *              0 - Ok
     *              1 - Timeout
     *              2 - PIN Failed
     */
    public int getLastPairingStatus() {
        return mDeviceListManager.getLastPairingStatus();
    }

    /**
     * @brief This method returns the host address of the BluetoothAdapter.
     * @return String: The BT host address returned by BTAdapter
     */
    public String getBtMacAddress()  {
        return this.mBluetoothProxy.getBtMacAddress();
    }

    /**
     * @brief This method will fetch the all deviceSettings stored in the DB
     * @return ArrayList&lt;DeviceData&gt; : ArrayList for DeviceData
     */
    public ArrayList<DeviceData> getAllDeviceSettings() {
        return mDeviceListManager.getAllDeviceSettings();
    }

    /**
     * @brief This method is to get IAvrcpController object
     * @return IAvrcpController: Avrcp controller object
     */
    public IAvrcpController getIAvrcpController() {
        return this.mBluetoothProxy.getIAvrcpController();
    }

    /**
     * @brief Method called when there is a change in favorite device list.
     * @param favoriteList : Represents list with favorite device ids.
     */
    @Override
    public void favoriteDeviceListChanged(List<String> favoriteList) {
        TraceLog.entryLog();
        mFavoriteDeviceList = new ArrayList<>(favoriteList);
        mProjectionProxy.checkAndNotifyFavoriteChangeStatusToDmm();
        mEventProducer.notifyFavoriteDeviceListChanged(favoriteList);
        setPersonalAccountDeviceData(favoriteList);
        notifyActivePhoneChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set MultiPhoneSupport option
     * @param status : True if MultiPhone support enable otherwise false
     * @throws RemoteException : To catch remote exception
     */
    public void performSetMultiPhoneSupport(boolean status) {
        TraceLog.entryLog();
        //CACDF-104354 : Device disconnection is already handled in this method. So removing the
        //unwanted code(mDeviceListManager.setMultiPhoneSupport(status)). Also, Userset active Phone
        //condition is not handled in the unwanted code.
        boolean multiPhoneStatus = mDeviceListManager
                .getGlobalSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID,
                        DeviceServiceConstants.COLUMN_SETTINGS_TYPE_MULTIPHONE)
                == DeviceServiceConstants.CONST_ENABLED;
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERFSETMULTIPHSUPPORT_ARG_STATUS,
                status,
                "DevConnMgrService ConnPolicyMgr performSetMultiPhoneSupport arg status : " + status);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERFSETMULTIPHSUPPORT_MULTIPHONE_STATUS,
                multiPhoneStatus,
                "DevConnMgrService ConnPolicyMgr performSetMultiPhoneSupport multiPhoneStatus : "
                        + multiPhoneStatus);
        if (multiPhoneStatus == status) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "No change to current "
                    + "mMultiPhoneSupportEnabled status");
        } else {
            mDeviceListManager.addSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID,
                    DeviceServiceConstants.COLUMN_SETTINGS_TYPE_MULTIPHONE,
                    status ? DeviceServiceConstants.CONST_ENABLED : DeviceServiceConstants.CONST_DISABLED);
            mEventProducer.notifyMultiPhoneSupportStatusChange(status);
            if (status) {
                this.mBluetoothProxy.setAutoConnection(false);
                startAutoConnection(DeviceConstants.PROFILE_HFP,
                        DeviceConstants.ConnectionState.DISCONNECTED);
            }
        }

        if (!status) {
            List<DeviceData> connectedDeviceList =
                    getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
            String activePhone = getActivePhone();
            if (connectedDeviceList.size() > DeviceServiceConstants.DEVICE_COUNT_ONE) {
                for (DeviceData deviceData : connectedDeviceList) {
                    if (deviceData != null && deviceData.getDeviceId() != null) {
                        if (!deviceData.getDeviceId().equals(activePhone)) {
                            this.mBluetoothProxy.addDisconnectHfpToQueue(deviceData.getDeviceId());
                        }
                    } else {
                        TraceLog.log(DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                    }

                }
            }
            // CACDF-95895 - check and disconnect, if any HFP connect request in progress
            if (isMaximumHfpConnected()) {
                this.mBluetoothProxy.checkAndDisconnectIfAnyHfpRequest();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for check MultiPhoneSupport Enable/Disable
     * @return boolean : True if MultiPhone support enable otherwise false
     */
    public boolean isMultiPhoneSupportEnabled() {
        TraceLog.entryLog();
        Boolean multiPhoneStatus = mDeviceListManager
                .getGlobalSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID,
                        DeviceServiceConstants.COLUMN_SETTINGS_TYPE_MULTIPHONE)
                == DeviceServiceConstants.CONST_ENABLED;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Multi support enabled " + multiPhoneStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_IS_MULTIPHONE_SUPPORT_ENABLED,
                multiPhoneStatus,
                "DevConnMgrService ConnPolicyMgr isMultiPhoneSupportEnabled : " + multiPhoneStatus);
        TraceLog.exitLog();
        return multiPhoneStatus;
    }

    /**
     * @brief Function used to add the DeviceData to the Device list Map.
     * @param deviceData : instance of DeviceData
     */
    private DeviceData addDeviceToDeviceListMap(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null && mGlobalDndStatus) {
            deviceData.setDndStatus(mGlobalDndStatus);
        }
        this.mBluetoothProxy.updateProfilesConnectionStatus(deviceData);
        this.mBluetoothProxy.addDeviceToDeviceListMapWithLog(deviceData);
        return deviceData;
    }

    /**
     * @brief Function to get the connection status of a particular device
     * @param  deviceId : deviceId of the device
     * @return int : Connection status
     */
    public int getHfpConnectionStatus(String deviceId) {
        return this.mBluetoothProxy.getHfpConnectionStatus(deviceId);
    }

    /**
     * @brief Function to get the connection status of a particular device
     * @param  deviceId : deviceId of the device
     * @return int : Connection status
     */
    public int getConnectionStatus(String deviceId, int profileType) {
        TraceLog.entryLog();
        int status = DeviceUtility.getConnectionStatus(sPairedDeviceListMap.getDeviceData(deviceId), profileType);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This function broadcast callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    @Override
    public void notifyBroadCastCallbacks(int notificationType, Bundle bundle) {
        mEventProducer.notifyBroadCastCallbacks(notificationType, bundle);
    }

    /**
     * @brief Method used to sort the connected device list based on favorite / sorted device list.
     * @param deviceList : List of connected devices.
     * @return List&lt;BluetoothDevice&gt; : Represents the sorted connected devices list.
     */
    @Override
    public List<BluetoothDevice> getSortedConnectedDeviceList(List<BluetoothDevice> deviceList) {
        TraceLog.entryLog();

        List<BluetoothDevice> sortedDeviceList
                = mDeviceListManager.getSortedConnectedDeviceList(deviceList);

        TraceLog.exitLog();
        return sortedDeviceList;
    }

    /**
     * @brief Method to start Autoconnection from queue
     */
    @Override
    public void startAutoConnectionFromQueue() {
        TraceLog.entryLog();
        new Thread(() ->
            startAutoConnection(DeviceConstants.PROFILE_HFP,
                        DeviceConstants.ConnectionState.DISCONNECTED)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadStatus : Represents the download status.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadStatus) {
        boolean cacheStatus = mPhoneServiceInterface.getCacheContactsAvailability(deviceId);
        if (mBluetoothProxy.checkPbapConnectionValidity(deviceId, getMarketType(), cacheStatus)) {
            mEventProducer.notifyDownloadStateChanged(deviceId, downloadStatus);
        }

    }

    /**
     * @brief Method used for notifying phone book size based on path.
     * @param deviceId : Represents the device id.
     * @param path : Represents the path.
     * @param size : Represents the size.
     */
    @Override
    public void notifyDownloadPhoneBookSize(String deviceId, String path, int size) {
        mEventProducer.notifyDownloadPhoneBookSize(deviceId, path, size);
    }

    /**
     * @brief Method used to get Bt-ON status.
     * @return boolean : Status for Bt-ON state.
     */
    @Override
    public boolean getBtOnStatus() {
        return this.mBluetoothProxy.getBtOnStatus();
    }

    /**
     * @brief Method used to notify when the A2dp connection triggered.
     * @param deviceId : DeviceId of the current device.
     */
    @Override
    public void notifyA2dpConnectionCalled(String deviceId) {
        this.mBluetoothProxy.notifyA2dpConnectionCalled(deviceId);
    }

    /**
     * @brief Method used to clear current device data from map.
     * @param deviceId : Device Id.
     */
    @Override
    public void clearDeviceIdFromMap(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device Id: " + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONN_PLCY_MNGR_CLR_DEVID_FROM_MAP,
                deviceId);
        this.mBluetoothProxy.removeConnectionRequest(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the connection lost popup disconnection device details
     * @param disconnectionProgress : device details
     */
    @Override
    public void setLostDisconnectionProgress(String disconnectionProgress) {
        this.mBluetoothProxy.setLostPopupDisconnectionProgress(disconnectionProgress);
    }

    /**
     * @brief Method used to notify phone number to service
     * @param deviceId : Id of device
     * @param phoneNumber : phone number of device
     */
    @Override
    public void notifyDevicePhoneNumber(String deviceId, String phoneNumber) {
        mEventProducer.notifyDevicePhoneNumber(deviceId, phoneNumber);
    }

    /**
     * @brief This method will update the sorted device arraylist
     *          and notify if there is any change in list
     * @param sortedDeviceList :  ArrayList&lt;String&gt; - Arraylist of sorted device list
     */
    @Override
    public void notifySortedDeviceListChanged(ArrayList<String> sortedDeviceList) {
        TraceLog.entryLog();
        mEventProducer.notifySortedDeviceListChanged(sortedDeviceList);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle HFP profile connection state change
     * @param device : Instance of BluetoothDevice info
     * @param hfpStatus : Current HFP status
     */
    private void handleHfpStateChange(BluetoothDevice device, int hfpStatus) {
        TraceLog.entryLog();
        if (device != null) {

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_NAME + device.getName()
                    + ", HFP status = " + hfpStatus);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_ARG_HPF_STATUS,
                    hfpStatus);
            if (device.getName() != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_DEVICE_NAME,
                        device.getName());
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_DEVICE_NAME_NULL);
            }
            String deviceId = device.getAddress();
            updateProfileStatus(DeviceConstants.PROFILE_HFP, hfpStatus, deviceId);
            switch (hfpStatus) {
                case DeviceConstants.ConnectionState.CONNECTED:
                    actionStateConnected(device);
                    setLastActiveState(deviceId,
                            DeviceConstants.PROFILE_HFP,
                            DeviceConstants.ConnectionState.CONNECTED);
                    disableProjectionState(deviceId, DeviceConstants.PROFILE_HFP);
                    break;

                case DeviceConstants.ConnectionState.DISCONNECTED:
                    //Jira Bug Fix CACDF-2849
                    this.mBluetoothProxy.setPbapDownloadStatus(false);

                    //Jira Bug Fix CACDF-37186
                    //if there are download contacts for the device, pbap status should be
                    // updated unless user delete phonebook data
                    checkAndEnablePbapDownloadStatus(device);

                    setLastActiveState(deviceId,
                            DeviceConstants.PROFILE_HFP,
                            DeviceConstants.ConnectionState.DISCONNECTED);
                    DeviceData deviceData = getDeviceData(deviceId);
                    if (DeviceUtility.isConnected(deviceData, DeviceConstants.PROFILE_PBAP)) {
                        this.mBluetoothProxy.addDisconnectPbapToQueue(deviceId);
                    }
                    if (DeviceUtility.isConnected(deviceData, DeviceConstants.PROFILE_MAP)) {
                        this.mBluetoothProxy.addDisconnectMapToQueue(deviceId);
                    }
                    this.mBluetoothProxy.removePendingMessagesFromMap(device);
                    // If received the disconnection status and previously 3 devices are connected,
                    // then we need to check and call PBAP connection request. Fix - CACDF-31133
                    this.mBluetoothProxy.checkAndUpdatePbapStatus(deviceId, mAutoDownload);
                    break;

                default:
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Unhandled HFP status");
                    break;
            }

            mEventProducer.notifyHfpConnectionStateChanged(device, hfpStatus);

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_BT_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check and enable PBAP download status
     * @param device : Instance of BluetoothDevice
     */
    private void checkAndEnablePbapDownloadStatus(BluetoothDevice device) {
        TraceLog.entryLog();
        if (mPhoneServiceInterface.getMarketType() == DeviceServiceConstants.MARKET_TYPE_EMEA) {
            boolean cacheStatus = mPhoneServiceInterface.getCacheContactsAvailability(device
                    .getAddress());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CACHE_STATUS, cacheStatus);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_NAME
                    + device.getName()
                    + ", cache status = " + cacheStatus);
            mBluetoothProxy.setPbapDownloadStatus(cacheStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will disable projection profile when hfp/a2dp is connected
     * @param deviceId : Instance of BluetoothDevice info
     */
    private void disableProjectionState(String deviceId, int profile) {
        TraceLog.entryLog();
        TraceLog.log(DeviceServiceConstants.TAG, "disableProjectionState - ");
        // CACDF-58651 : Last mode should be cleared only when Projection is in active.
        if (deviceId != null && !isAnyProjectionActive()) {
            boolean isProfileEnabled = isDeviceProfileEnabled(deviceId, profile);
            if (isProfileEnabled) {
                // clear last active projection state
                clearLastActiveState();
            } else {
                TraceLog.log(DeviceServiceConstants.TAG, "profile " + profile +  " disabled");
            }
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "device data null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle projection state change.
     * @param deviceData : Instance of DeviceData.
     * @param profile : Profile type.
     * @param profileStatus : Profile status.
     */
    private void handleProjectionStateChange(DeviceData deviceData,
                                             int profile, int profileStatus) {
        TraceLog.entryLog();
        if (mConnectionManager != null && deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_NAME + deviceData
                    .getDeviceName() + ", Profile status = " + profileStatus
                    + " Profile Type : " + profile);
            if (deviceData.getDeviceName() != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_DEV_NAME,
                        deviceData.getDeviceName());
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_BT_DEVICE_NULL);
            }
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLPROJSTATECHNGE_PROF_STS_PROF_TYPE,
                    new Integer[] {profileStatus, profile},
                    "DevConnMgrService ConnPolicyMgr handleProjectionStateChange Profile status : "
                            + profileStatus + ", Profile Type : " + profile);

            // Fix for CACDF-109253 : update the disconnected/connected status into DB.
            // CACDF-58436: Do not clear last active projection upon disconnection
            if (isIgnitionStatusOn()
                    && !isProjectionActiveInOtherDevice(deviceData.getDeviceId())) {
                setLastActiveState(deviceData.getDeviceId(), profile, profileStatus);
            } else {
                // Do not clear last active state if ignition is off, or projection is disconnected
            }

            int connectionManagerDevId = deviceData.getConnectionManagerDevId();
            DeviceInformation deviceInformation = mConnectionManager
                    .getDeviceInfo(connectionManagerDevId);
            if (deviceInformation != null) {
                Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();
                mProjectionProxy.updateActiveProjectionCapabilities(deviceData, activeCapabilities, profileStatus);

            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceInformation is null ");
                sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_DEVICE_INFO_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceData or mConnectionManager is null ");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_DEVICE_DATA_OR_CONN_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if projection is active in any another device
     * @param deviceId : Id of device
     * @return boolean : true if projection is active in any other device
     */
    private boolean isProjectionActiveInOtherDevice(String deviceId) {
        boolean isActive = !isProjectionActive(deviceId) && isAnyProjectionActive();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_PROJECTION_ACTIVE_IN_OTHER_DEVICE, isActive + deviceId);
        return isActive;
    }

    /**
     * @brief Function used to handle A2DP profile connection state change
     * @param device : Instance of BluetoothDevice info
     * @param a2dpStatus : Current A2dp status
     */
    private void handleA2dpStateChange(BluetoothDevice device, int a2dpStatus) {
        TraceLog.entryLog();
        if (device != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_NAME + device.getName()
                    + ",A2DP status = " + a2dpStatus);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_ARG_HPF_STATUS,
                    a2dpStatus,
                    "DevConnMgrService ConnPolicyMgr handleA2dpStateChange HFP status : "
                            + a2dpStatus);
            if (device.getName() != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_DEV_NAME,
                        device.getName(),
                        "DevConnMgrService ConnPolicyMgr handleA2dpStateChange Device Name : "
                                + device.getName());
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_DEV_NAME_IS_NULL);
            }
            updateProfileStatus(DeviceConstants.PROFILE_A2DP, a2dpStatus, device.getAddress());
            switch (a2dpStatus) {
                case DeviceConstants.ConnectionState.CONNECTED:
                    actionBtsaStateConnected(device);
                    setLastActiveState(device.getAddress(),
                            DeviceConstants.PROFILE_A2DP,
                            DeviceConstants.ConnectionState.CONNECTED);
                    disableProjectionState(device.getAddress(), DeviceConstants.PROFILE_A2DP);
                    break;

                case DeviceConstants.ConnectionState.DISCONNECTED:
                    setLastActiveState(device.getAddress(),
                            DeviceConstants.PROFILE_A2DP,
                            DeviceConstants.ConnectionState.DISCONNECTED);
                    this.mBluetoothProxy.addDisconnectAvrcpToQueue(device.getAddress());
                    break;

                default:
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Unhandled A2DP status");
                    break;
            }
            mEventProducer.notifyA2dpConnectionStateChanged(device, a2dpStatus);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
            sLogUtility.info(DeviceManagerServiceLogIds.CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_BT_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle AVRCP profile connection state change
     * @param device : Instance of BluetoothDevice info
     * @param avrcpStatus : Current Avrcp status
     */
    private void handleAvrcpStateChange(BluetoothDevice device, int avrcpStatus) {
        TraceLog.entryLog();
        if (device != null) {
            int a2dpStatus = DeviceConstants.ConnectionState.DISCONNECTED;
            if (this.mBluetoothProxy.isDeviceProfileConnected(device.getAddress(), DeviceConstants
                    .PROFILE_A2DP)) {
                a2dpStatus = DeviceConstants.ConnectionState.CONNECTED;
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "A2dp status = " + a2dpStatus);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_AVRCP_STATE_CHNGE_A2DP_STATUS,
                    a2dpStatus,
                    "DevConnMgrService ConnPolicyMgr handleAvrcpStateChange A2dp status : "
                            + a2dpStatus);
            if (a2dpStatus == DeviceConstants.ConnectionState.CONNECTED || avrcpStatus
                    == DeviceConstants.ConnectionState.DISCONNECTED) {
                if (a2dpStatus == DeviceConstants.ConnectionState.CONNECTED && avrcpStatus
                        == DeviceConstants.ConnectionState.DISCONNECTED) {
                    String deviceId = device.getAddress();
                    if (!deviceId.equals(mBluetoothProxy.getDmDisconnectedDevice())) {
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_HNDLE_AVRCP_PLATFORM_RQSTD);
                        this.mBluetoothProxy.setPlatformRequested(true);
                    }
                    this.mBluetoothProxy.addDisconnectA2dpToQueue(device.getAddress());
                } else {
                    updateProfileStatus(DeviceConstants.PROFILE_AVRCP, avrcpStatus, device
                            .getAddress());
                    mEventProducer.notifyAvrcpConnectionStateChanged(device, avrcpStatus);
                }
            } else if ((a2dpStatus == DeviceConstants.ConnectionState.DISCONNECTED)
                    && (avrcpStatus == DeviceConstants.ConnectionState.CONNECTED)) {
                this.mBluetoothProxy.addDisconnectAvrcpToQueue(device.getAddress());
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_UNHANDLED_STATUS);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_HNDLE_AVRCP_STATE_CHNGEUNHNDLD_STS);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_HNDLE_AVRCP_STATE_CHNGE_BT_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update current Active phone
     * @param deviceId : Device Id of updating device
     * @param profile : Profile whose state is changed
     * @param hfpStatus : Current hfp connection status
     *
     */
    public void updateActivePhone(String deviceId, int profile, int hfpStatus) {
        TraceLog.entryLog();
        if (DeviceConstants.PROFILE_HFP == profile) {
            if (deviceId != null && !deviceId.isEmpty()) {

                setLastConnectedPhone();
                if (hfpStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    mLastConnectedPhone = deviceId;
                } else if (hfpStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    if (deviceId.equals(mUserSetPhone)) {
                        mUserSetPhone = DeviceServiceConstants.STRING_EMPTY;
                    }
                } else {
                    //Do nothing.
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null or empty");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_UPDATE_ACTIVE_PHONE_DEVICE_IS_NULL);
            }
            notifyActivePhoneChanged();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is triggered from handleHfpStateChange method,
     *        when the condition is STATE_CONNECTED
     * @param device : Instance of BluetoothDevice info
     */
    private void actionStateConnected(BluetoothDevice device) {
        int pbapStatus = getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_PBAP);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " PBAP status = " + pbapStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_ACTION_STATE_CHANGED_PBAP_STATUS,
                pbapStatus,
                "DevConnMgrService ConnPolicyMgr actionStateConnected PBAP status : " + pbapStatus);

        if (mPhoneServiceInterface.getMarketType() != DeviceServiceConstants.MARKET_TYPE_EMEA) {
            mAutoDownload = DeviceConstants.TRUE;
        } else {
            mAutoDownload = DeviceConstants.FALSE;
        }

        //Jira Bug Fix CACDF-37186
        //if there are download contacts for the device, pbap status should be
        // updated unless user delete phonebook data
        checkAndEnablePbapDownloadStatus(device);
        if (mAutoDownload || this.mBluetoothProxy.isPbapDownloading()) {
            if (this.mBluetoothProxy.checkPbapConnectionRequired()) {
                // pbap of device should not be connected at this point when there is already
                // two devices connected
                if (pbapStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    updateProfileStatus(DeviceConstants.PROFILE_PBAP,
                            DeviceConstants.ConnectionState.CONNECTED,
                            device.getAddress());
                    mEventProducer.notifyPbapConnectionStateChanged(device, pbapStatus);
                    this.mBluetoothProxy.setPbapDownloadStatus(false);
                } else {
                    this.mBluetoothProxy.addConnectPbapToQueue(device.getAddress(), false);
                }
            } else {
                this.mBluetoothProxy.setPbapConnectedDevice(device.getAddress());
            }
        } else {
            this.mBluetoothProxy.addDisconnectPbapToQueue(device.getAddress());
        }
        int mapStatus = getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_MAP);
        if (mapStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
            this.mBluetoothProxy.addConnectMapToQueue(device.getAddress(), false);
        }
    }

    /**
     * @brief This method is triggered from handleA2dpStateChange method,
     *        when the condition is STATE_CONNECTED
     * @param device : Instance of BluetoothDevice info
     */
    private void actionBtsaStateConnected(BluetoothDevice device) {
        int avrcpStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        if (this.mBluetoothProxy.isDeviceProfileConnected(device.getAddress(), DeviceConstants
                .PROFILE_AVRCP)) {
            avrcpStatus = DeviceConstants.ConnectionState.CONNECTED;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "AVRCP status = " + avrcpStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_ACTION_BTSA_STATE_CHANGED_AVRCP_STATUS,
                avrcpStatus,
                "DevConnMgrService ConnPolicyMgr actionBtsaStateConnected AVRCP status : " + avrcpStatus);
        if (avrcpStatus == DeviceConstants.ConnectionState.CONNECTED) {
            updateProfileStatus(DeviceConstants.PROFILE_AVRCP, DeviceConstants.ConnectionState.CONNECTED,
                    device.getAddress());
            mEventProducer.notifyAvrcpConnectionStateChanged(device, avrcpStatus);
        } else if (avrcpStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
            this.mBluetoothProxy.addConnectAvrcpToQueue(device.getAddress(), false);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unhandled PBAP status");
        }
    }

    /**
     * @brief Function used to handle PBAP profile connection state change
     * @param pbapStatus : Current PBAP status
     * @param device : Instance of BluetoothDevice info
     */
    private void handlePbapStateChange(BluetoothDevice device, int pbapStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PBAP status = " + pbapStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_PBAP_STAT_CHANGED_PBAP_STATUS,
                pbapStatus,
                "DevConnMgrService ConnPolicyMgr handlePbapStateChange PBAP status : " + pbapStatus);
        if (device != null) {
            int hfpStatus = getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_HFP);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HFP status = " + hfpStatus);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_PBAP_STAT_CHANGED_HFP_STATUS,
                    hfpStatus);
            if (hfpStatus == DeviceConstants.ConnectionState.CONNECTED
                    || pbapStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                checkAndDisconnectPbapOnEmea(device.getAddress(), pbapStatus);
                updateProfileStatus(DeviceConstants.PROFILE_PBAP, pbapStatus, device.getAddress());
                mEventProducer.notifyPbapConnectionStateChanged(device, pbapStatus);
            } else if ((hfpStatus == DeviceConstants.ConnectionState.DISCONNECTED)
                    && (pbapStatus == DeviceConstants.ConnectionState.CONNECTED)) {
                this.mBluetoothProxy.addDisconnectPbapToQueue(device.getAddress());
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_UNHANDLED_STATUS);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device is null ");
            sLogUtility.info(DeviceManagerServiceLogIds.CONN_POLICY_MGR_HANDLE_HFP_STATE_CHANGE_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to handle PBAP connection during EMEA market.
     * @param address : represents device address
     * @param pbapStatus : pbap connection status.
     */
    private void checkAndDisconnectPbapOnEmea(String address, int pbapStatus) {
        // if marketArea is EMEA & Cache is not available for connected phone
        // & Connection is not requested from DM side, PBAP should be disconnected.
        if (!mBluetoothProxy.isPbapRequestedFromDm(address)
                && getMarketType() == DeviceServiceConstants.MARKET_TYPE_EMEA
                && pbapStatus == DeviceConstants.ConnectionState.CONNECTED
                && !mPhoneServiceInterface.getCacheContactsAvailability(address)) {
            this.mBluetoothProxy.addDisconnectPbapToQueue(address);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PBAP disconnect called");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_CHK_DISCONNECT_CALLED);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PBAP disconnect conditions not met");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_CHK_DCNT_PBAP_EMEA_NOT_MET);
        }
    }

    /**
     * @brief Function used to handle MAP profile connection state change
     * @param device : Instance of BluetoothDevice info
     * @param mapStatus : Current MAP status
     */
    private void handleMapStateChange(BluetoothDevice device, int mapStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "MAP status = " + mapStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_MAP_STAT_CHANGED_MAP_STATUS,
                mapStatus,
                "DevConnMgrService ConnPolicyMgr handleMapStateChange MAP status : " + mapStatus);
        if (device != null) {
            int hfpStatus = getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_HFP);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HFP status = " + hfpStatus);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_MAP_STAT_CHANGED_HFP_STATUS,
                    hfpStatus);
            if (hfpStatus == DeviceConstants.ConnectionState.CONNECTED
                    || mapStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                updateProfileStatus(DeviceConstants.PROFILE_MAP, mapStatus, device.getAddress());
            } else if ((hfpStatus == DeviceConstants.ConnectionState.DISCONNECTED)
                    && (mapStatus == DeviceConstants.ConnectionState.CONNECTED)) {
                this.mBluetoothProxy.addDisconnectMapToQueue(device.getAddress());
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_UNHANDLED_STATUS);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device is null ");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_MAP_STAT_CHANGED_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sends notification to HMI.
     * @param status     : pairing status to be sent to HMI.
     * @param deviceData : Device data of the paired device.
     */
    private void notifyPairingStatus(int status, DeviceData deviceData) {
        TraceLog.entryLog();
        if (!this.mBluetoothProxy.isAutoConnection()
                && (!isAnyProjectionActive()
                || getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_LIFE
                || status == DeviceConstants.SUCCESS)) {
            //Method used to notify the user requested pairing to PS.
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIFY_PAIRING_STATUS, status);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "CPM Notify pairing status " + status);
            if (deviceData != null) {
                mBluetoothProxy.cancelPairingSuccessTimer(deviceData.getBluetoothAddress());
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "notifyPairingStatus"
                        + " Device data null");
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_NOTIFY_PAIRING_STATUS_DEVICE_DATA_NULL);
            }
            //CACDF-135379 : Blocking of PU0047 display during pairing sequence handled in phoneservice
            //Removed pairing success condition checking and notification of hfp.
            mEventProducer.notifyPairingStatus(status, deviceData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify profile connection status change to HMI
     * @param profile : Bluetooth Profile hfp/ pbap
     * @param status : Current status of device connection
     * @param deviceId : Connected device ID
     */
    private void updateProfileStatus(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.PROFILE_STATUS_PROFILE,
                new Integer[]{profile, status}, "devicId" + deviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId
                + CPM_VAL_PROFILE + profile + "]");
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "status = " + status);
        BluetoothDevice bluetoothDevice = this.mBluetoothProxy.getDeviceFromId(deviceId);
        if (bluetoothDevice != null) {
            DeviceData deviceData = getDeviceDataFromDeviceListMap(bluetoothDevice);
            if (deviceData != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device Data"
                        + deviceData.toString());
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDATE_PROF_STATUS_DEVICE_DATA,
                        deviceData.toString(),
                        "DevConnMgrService ConnPolicyMgr updateProfileStatus DeviceData : " + deviceData.toString());
                switch (profile) {
                    case DeviceConstants.PROFILE_HFP:
                    case DeviceConstants.PROFILE_PBAP:
                    case DeviceConstants.PROFILE_MAP:
                    case DeviceConstants.PROFILE_A2DP:
                    case DeviceConstants.PROFILE_AVRCP:
                    case DeviceConstants.PROFILE_CAR_PLAY:
                    case DeviceConstants.PROFILE_ANDROID_AUTO:
                    case DeviceConstants.PROFILE_CAR_LIFE:
                        this.mBluetoothProxy.updateProfileMapForDevice(deviceData, status, profile);
                        break;
                    default:
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profile null");
                        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDATEPROFSTS_INVALID_PROF,
                                "DevConnMgrService ConnPolicyMgr updateProfileStatus invalid profile",
                                "DevConnMgrService ConnPolicyMgr updateProfileStatus invalid profile");
                        break;
                }

                if ((profile == DeviceConstants.PROFILE_HFP || profile == DeviceConstants.PROFILE_A2DP)
                        && status == DeviceConstants.ConnectionState.CONNECTING) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            CPM_CASCBTH + profile);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            CPM_CASCBTH + status);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "DEVICE_id" + deviceId);

                    //Sending broadcast when a profile is in connecting state.
                    mEventProducer.checkAndSendConnectingBroadcastToHmi(profile, deviceId);
                }
                // CACAQ-19008 : Show connecting text if HFP or A2DP
                // autoconnection is false and profile status is connecting.
                if (profile == DeviceConstants.PROFILE_HFP || profile == DeviceConstants.PROFILE_A2DP) {
                    if (status == DeviceConstants.ConnectionState.CONNECTING && !mIsHfpOrA2dpAutoconnection) {
                        deviceData.setProfileConnectingTextShowStaus(profile, true);
                    } else {
                        deviceData.setProfileConnectingTextShowStaus(profile, false);
                    }
                }
                notifyDeviceDataWhenChanged(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DIV_DATA_NULL);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDATEPROFSTS_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDATEPROFSTS_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from method pairStatus
     *        when the condition is BOND_NONE
     * @param deviceData : DeviceData data name from BluetoothDevice object
     */
    private void actionStateBondNone(DeviceData deviceData, Intent intent) {
        TraceLog.entryLog();
        if (deviceData != null && deviceData.getDeviceId().equals(mLastPairRequestedId)) {
            // Disable scan mode when BOND_NONE for pairing device is received.
            enableScanMode(false, false);
        } else {
            // Do not disable scan mode when BOND_NONE for other devices is received.
        }
        if (mIsBonding) {
            //no need to set pairing status if device is deleted.
            mLastPairingStatus = DeviceConstants.LAST_PAIRING_STATUS_FAILED;
        }
        if (deviceData != null) {
            // CACDF-2139 Start - Last Pairing status was not saved to DB.
            if (intent != null) {
                if (mIsBonding) {
                    //no need to set pairing status if device is deleted.
                    int reason = intent.getIntExtra(DeviceServiceConstants.EXTRA_REASON, 0);
                    mLastPairingStatus = (reason == DeviceServiceConstants.UNBOND_REASON_AUTH_TIMEOUT)
                            ? DeviceConstants.LAST_PAIRING_STATUS_TIMEOUT : DeviceConstants.LAST_PAIRING_STATUS_FAILED;
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_LAST_PAIRING_FAILED_STATUS,
                            new Integer[]{reason, mLastPairingStatus},
                            "LastPairingStatus " + mLastPairingStatus);
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mIsBonding is false");
                }

            }
            mDeviceListManager.addLastPairingStatus(deviceData.getDeviceId(), mLastPairingStatus);
            // CACDF-2139 End - Last Pairing status was not saved to DB.
            if (deviceData.getDeviceId() != null && !mStopBtPairing && mIsBonding && mDeviceName != null
                    && mDeviceName.equals(deviceData.getDeviceName())
                    && deviceData.getDeviceId().equals(mLastPairRequestedId) && mIsPairingFailureRequired) {
                notifyPairingStatus(DeviceConstants.FAILURE, deviceData);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_ACTION_STATE_BOND_NONE_DEVICE_DATA_NULL);
        }
        mIsPairingFailureRequired = true;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from method pairStatus
     *        when the condition is BOND_BONDED
     */
    private void actionStateBonded() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_STOP_BT_PAIRING_STATUS, mStopBtPairing);
        if (mStopBtPairing) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DELETE_DEVICE_CALLED_FRM_BONDED_STATE);
            deleteDevice(mDevice);
            enableScanMode(false, false);
            startAutoConnection(DeviceConstants.PROFILE_HFP,
                    DeviceConstants.ConnectionState.DISCONNECTED);
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for disconnecting and removing device from connection Manager Device list.
     * @param deviceData : Instance of DeviceData
     */
    private void disconnectAndRemoveDeviceFromCms(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mConnectionManager != null && deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            int connectionManagerDevId = deviceData.getConnectionManagerDevId();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData.id = [" + deviceId + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_DISCONNECT_AND_REMOVE_DEVICE_FROM_CMS, connectionManagerDevId);
            mConnectionManager.removeDeviceFromConnectionManagerList(connectionManagerDevId);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update "add device" button state.
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    public void updateAddDeviceButtonState(boolean enableStatus) {
        mEventProducer.updateAddDeviceButtonState(enableStatus);
    }

    /**
     * @brief Performs un-pairing of device if pairing is cancelled.
     */
    public void deleteDevice(BluetoothDevice device) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_DELETE_DEVICE);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CPM:deleteDevice device = [" + device + "]");
        if (device != null) {
            //If projection request is ongoing for the device that is to be deleted
            //Then cancel the ongoing projection request
            processProjectionCancelRequest(device.getAddress());
            BluetoothReflectionsHandler bluetoothReflectionsHandler
                    = new BluetoothReflectionsHandler(this);
            //CACDF-48780 : reset last active projection.
            String btAddress = device.getAddress();
            if (mConnectionManager != null
                    && mConnectionManager.isForceCapUpdating(getConnectionManagerId(btAddress))) {
                // CACDF-55505: Block 'removeDevice' API if force capability update is ongoing
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_DELETE_DEVICE_BLOCKED_FORCE_CAP_UPDATE_ONGOING);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CPM:deleteDevice blocked");
                mConnectionManager.setDeviceToDelete(device);
            } else {
                mProjectionProxy.checkAndSetLastActiveProjectionDevice(btAddress);
                bluetoothReflectionsHandler.unPairDevice(device);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_DELETE_DEVICE_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Performs cancel projection if projection request is ongoing for the device
     * @param deviceId : Device id
     */
    private void processProjectionCancelRequest(String deviceId) {
        TraceLog.entryLog();
        DeviceData deviceData = getDeviceData(deviceId);
        int connectionManagerDevId = DeviceServiceConstants.DEFAULT_VALUE;
        String value = mBluetoothProxy.getConnectionProgress();
        String profileName = mBtProfileQueueHandler.getProfileName(value);
        if (deviceData != null) {
            connectionManagerDevId = deviceData.getConnectionManagerDevId();
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEV_DATA_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROFILE_NAME,
                "profileName: " + profileName,
                "connectionManagerDevId: " + connectionManagerDevId);
        if (connectionManagerDevId != DeviceServiceConstants.DEFAULT_VALUE_ONE
                && mProjectionProxy.isProjectionRequestOngoing(connectionManagerDevId)) {
            mBtProfileQueueHandler.cancelProjectRequest(profileName, deviceId);
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_NOT_REQUESTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get connection progress value.
     * @return String :  current processing item
     */
    public String getConnectionProgress() {
        return mBluetoothProxy.getConnectionProgress();
    }

    /**
     * @brief Get the connection profile name.
     * @return String :  Profile name
     */
    public String getConnectionProfileName(String value) {
        return mBtProfileQueueHandler.getProfileName(value);
    }

    /**
     * @brief If HFP/A2DP profiles are connected for the device, it should be disconnected before invoking 'removeBond'
     * @param deviceId : Id of device
     */
    private void checkAndForceDisconnectBtProfiles(String deviceId) {
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            if (profileMap.get(DeviceConstants.PROFILE_HFP) == DeviceConstants.ConnectionState.CONNECTED) {
                forceDisconnectProfile(deviceId, DeviceServiceConstants.PROFILE_TYPE_HFP);
            }
            if (profileMap.get(DeviceConstants.PROFILE_A2DP) == DeviceConstants.ConnectionState.CONNECTED) {
                forceDisconnectProfile(deviceId, DeviceServiceConstants.PROFILE_TYPE_A2DP);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_CHECK_AND_FORCE_DISCONNECT_BT_PROFILES_NULL_DEVICE);
        }
    }

    /**
     * @brief Get integer device id from device using bt address
     * @param btAddress : Bluetooth address of device
     * @return int : integer device id
     */
    private int getConnectionManagerId(String btAddress) {
        int deviceId = DeviceServiceConstants.RESET;
        DeviceData deviceData = getDeviceData(btAddress);
        if (deviceData != null) {
            deviceId = deviceData.getConnectionManagerDevId();
        } else {
            // null device data
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_GET_CONNECTION_MANAGER_ID_NULL_DEVICE, btAddress);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_CONNECTION_MANAGER_ID, deviceId + "-" + btAddress);
        return deviceId;
    }

    /**
     * @brief Initiates pairing of device.
     * @param intent : pairing request intent
     * @param device : BluetoothDevice instance to get device details
     */
    private synchronized void pairDevice(Intent intent, BluetoothDevice device) {
        TraceLog.entryLog();
        if (intent != null) {
            mDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            int pairCode = intent.getIntExtra(BluetoothDevice.EXTRA_PAIRING_KEY,
                    DeviceServiceConstants.DEFAULT_VALUE);
            if (device != null) {
                //FRRM-19225: if CP disconnection needed, do not notify CMS instead notify HMI
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_DISCONN_CP_NEEDED, mIsCpDisconnectionNeeded);
                if (isProjectionActive(device.getAddress()) && getActiveProjectionProfile()
                        != DeviceConstants.PROFILE_CAR_LIFE && !mIsCpDisconnectionNeeded) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE + device.getAddress()
                            + " has active projection. Pair request to HMI blocked");
                    if (mConnectionManager != null) {
                        mConnectionManager.notifyPairingRequest(device.getAddress(), String.valueOf(pairCode));
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    }
                } else {
                    //FRRM-19225: reset cp disconnection flag on notifying pair request to HMI
                    mIsCpDisconnectionNeeded = false;
                    DeviceData deviceData = new DeviceData();
                    deviceData.setDeviceName((device.getName() == null
                            || device.getName().equals(DeviceServiceConstants.CONST_EMPTY))
                            ? DeviceServiceConstants.DEFAULT_BLUETOOTH_DEVICE_NAME : device.getName());
                    deviceData.setDeviceId(device.getAddress());
                    deviceData.setBluetoothAddress(device.getAddress());
                    //notifyPairRequest used to notify pairCode to the HMI
                    deleteDeviceAndNotify(device.getAddress(), false);
                    mEventProducer.notifyPairRequest(pairCode, deviceData);
                    this.mBluetoothProxy.startAuthenticationWaitTimer(deviceData);

                    TraceLog.log(String.valueOf(Log.DEBUG), "pairDevice: " + pairCode);
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_PAIR_CODE,
                            pairCode,
                            "DevConnMgrService ConnPolicyMgr pairDevice pairCode : " + pairCode);
                }
                if (mDevice != null) {
                    mDeviceName = DeviceUtility.getUnicodeWrapString(mDevice.getName());
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceName is "
                            + mDeviceName);
                } else {
                    mDeviceName = DeviceConstants.STRING_EMPTY;
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mDevice is null");
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_MDEVICE_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "device Value is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_DEVICE_NULL);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_INTENT_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method for delete device and notify status to HMI.
     * @param deviceId : Device Address.
     * @param isMaxReached : True if deleted device is least used device otherwise false
     */
    private void deleteDeviceAndNotify(String deviceId, boolean isMaxReached) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + "]"
                + " isMaxReached : " + isMaxReached);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DELETE_DEVICE_AND_NOTIFY,
                "DevId[" + deviceId + "]isMax " + isMaxReached);
        if (deviceId != null && !deviceId.isEmpty()) {
            DeviceData deviceData = getDeviceData(deviceId);
            int connectionManagerDevId = DeviceServiceConstants.DEFAULT_VALUE;
            boolean isBtProfileSupported = false;
            if (deviceData != null) {
                isBtProfileSupported = this.mBluetoothProxy.isBtProfilesSupported(deviceData
                        .getSupportingProfiles());
                connectionManagerDevId = deviceData.getConnectionManagerDevId();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device data value ,"
                        + deviceData.toString());
            }
            if ((mLastRemovedDeviceId != null && mLastRemovedDeviceId.equals(deviceId))
                    || !mProjectionProxy.isUsbProjectionSupported(deviceId)) {
                /*CACDF-30739: Clear mLastRemovedDeviceId for wired only devices
                Wired only devices does not get BOND_NONE event, hence variable needs to be cleared from here.*/
                if (mProjectionProxy.isUsbProjectionSupported(deviceId) && !isBtProfileSupported) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_DELETE_DEVICE_AND_NOTIFY_LAST_REMOVED_ID_CLEARED,
                            mLastRemovedDeviceId);
                    setLastRemovedDeviceId(null);
                }
                if (!isProjectionActive(deviceId)) {
                    //CACDF-111111 : If projection request is ongoing for the device that is to be deleted
                    //Then cancel the ongoing projection request
                    processProjectionCancelRequest(deviceId);
                    // Remove device from Connection Manager device list.
                    disconnectAndRemoveDeviceFromCms(deviceData);
                    // Remove device from DM list
                    notifyDeletion(deviceId, connectionManagerDevId, deviceData);
                } else {
                    // Device deletion blocked due to active projection in device
                    sLogUtility.warn(DeviceManagerServiceLogIds.CPM_DELETE_DEVICE_AND_NOTIFY_BLOCKED_PROJECTION_ACTIVE);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "delete request not from HMI");
                boolean isSupportChanged = this.mBluetoothProxy.removeBtSupportingProfiles(deviceId);
                this.mBluetoothProxy.removeDevicesFromMap(deviceId, connectionManagerDevId);
                // Notify DMM about BT support update
                if (isSupportChanged) {
                    mProjectionProxy.notifyBtSupportToDmm(deviceId);
                } else {
                    // Avoid redundant notification
                }
                //Device is deleted, Removing the device data from excluded list
                addToExcludedList(deviceId, DeviceConstants.ConnectionState.CONNECTED);
                //Device is deleted, Removing the deleted device from reconnection list
                mReconnectionList.remove(deviceId);
                if (!isMaxReached) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isMaxReached");
                    mEventProducer.notifyPairedDeviceListChanged();
                    mEventProducer.notifyDeviceDeletion(deviceId, false, deviceData);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceId is null or empty");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_DELETE_DEVICE_AND_NOTIFY_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify deletion
     * @param deviceId : Device Id of device
     * @param connectionManagerDevId : Connection manager id of device
     * @param deviceData : Device data
     */
    private void notifyDeletion(String deviceId, int connectionManagerDevId, DeviceData deviceData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + "], connectionManagerDevId = ["
                + connectionManagerDevId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_NOTIFY_DELETION,
                connectionManagerDevId, deviceId);
        if (deviceId != null) {
            mDeviceListManager.removeDevice(deviceId);
            //FRCR-1424:If one device deleted, check whether that is a
            // permanent device and not type 2 device
            // and if there is any type 2 temp device, make the type 2 temp device as permanent
            //FRCR-1424,CACDF-147953:Profile map is not setting properly when type 2 device
            // is changed to permanent
            if (deviceData != null && deviceData.getBluetoothAddress() != null
                    && !deviceData.getBluetoothAddress().isEmpty()
                    && !DeviceUtility.isType2TempDevice(deviceData)) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIFY_DELETION_PERM_DEVICE);
                if (sPairedDeviceListMap != null && !sPairedDeviceListMap.isEmpty()) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_PAIRED_LIST_MAP_NOT_NULL);
                    DeviceData type2DeviceData = null;
                    for (Map.Entry<String, DeviceData> dataEntry : sPairedDeviceListMap.entrySet()) {
                        DeviceData deviceDataMap = sPairedDeviceListMap.getDeviceData(dataEntry.getKey());
                        boolean isType2TempDevice;
                        if (deviceDataMap != null) {
                            isType2TempDevice = DeviceUtility.isType2TempDevice(deviceDataMap);
                            if (isType2TempDevice) {
                                type2DeviceData = deviceDataMap;
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_NOTIFY_DELETION_TYPE2_DEVICE_DATA, type2DeviceData.toString());
                                break;
                            }
                        } else {
                            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_PAIRED_LIST_MAP_DEV_DATA_NULL);
                        }
                    }
                    if (type2DeviceData != null) {
                        type2DeviceData.setDeviceType(DeviceConstants.DEVICE_PERM);
                        mDeviceListManager.addDevice(type2DeviceData);
                        sPairedDeviceListMap.put(type2DeviceData.getDeviceId(), type2DeviceData);
                    } else {
                        sLogUtility.warn(DeviceManagerServiceLogIds.CPM_NOTIFY_DELETION_TYPE2_DEVICE_DATA_NULL);
                    }
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.CPM_PAIRED_DEVICE_LIST_MAP_EMPTY);
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIFY_DELETION_TEMP_DEVICE);
            }
            this.mBluetoothProxy.removeDevicesFromMap(deviceId, connectionManagerDevId);
            removeDeviceFromDeviceListMap(deviceId);
            this.mBluetoothProxy.removeDeviceStatusEntry(deviceId);
            //Device is deleted, Removing the device data from excluded list
            addToExcludedList(deviceId, DeviceConstants.ConnectionState.CONNECTED);
            //Device is deleted, Removing the deleted device from reconnection list
            mReconnectionList.remove(deviceId);
            mEventProducer.notifyPairedDeviceListChanged();
            mEventProducer.notifyDeviceDeletion(deviceId, false, deviceData);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the connected device details
     * @param deviceId : Device address
     * @return DeviceData : Instance of DeviceData contains connected device details.
     * @throws RemoteException : To catch remote exception
     */
    @NonNull
    public DeviceData getConnectedDeviceDetails(String deviceId) {
        return this.mBluetoothProxy.getConnectedDeviceDetails(deviceId);
    }

    /**
     *  @brief to get connected device list
     *  @param profile : Profile type
     *  @return List&lt;DeviceData&gt; : list of device
     */
    @NonNull
    @Override
    public List<DeviceData> getConnectedDeviceList(int profile) {
        TraceLog.entryLog();

        List<DeviceData> list = new ArrayList<>();
        if (profile == DeviceConstants.PROFILE_ANDROID_AUTO
                || profile == DeviceConstants.PROFILE_CAR_LIFE
                || profile == DeviceConstants.PROFILE_CAR_PLAY) {
            list = mProjectionProxy.getProjectionConnectedDeviceList(profile);
        } else {
            List<BluetoothDevice> deviceList =
                    this.mBluetoothProxy.getBtConnectedDeviceList(profile);
            if (deviceList != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HFP connected device : "
                        + deviceList.size());
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_LIST_HFP_CONN_DEVICE,
                        deviceList.size());
                for (BluetoothDevice device : deviceList) {
                    DeviceData deviceData = getDeviceDataFromDeviceListMap(device);
                    if (deviceData != null) {
                        list.add(deviceData);
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device is Null");
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_LIST_DEVICE_IS_NULL);
            }
        }

        TraceLog.exitLog();
        return list;
    }

    /**
     * @brief Method used to get projection active device list
     * @return : List&lt;DeviceData&gt; List of active devices.
     */
    private List<DeviceData> getProjectionActiveDevices() {
        TraceLog.entryLog();
        List<DeviceData> list = new ArrayList<>();
        if (mConnectionManager != null) {
            List<DeviceInformation> projectionActiveDevices = mConnectionManager
                    .getActiveProjectionList();
            if (projectionActiveDevices != null) {
                for (DeviceInformation deviceInformation : projectionActiveDevices) {
                    for (DeviceData deviceData : sPairedDeviceListMap.values()) {
                        if (deviceData.getConnectionManagerDevId() == deviceInformation.getId()) {
                            list.add(deviceData);
                        }
                    }
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_PROJ_ACTIVE_DEVICES_CONN_MGR_NULL);
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection active devices :" + list);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_PROJ_ACTIVE_DEVICES,
                list.toString());
        return list;
    }

    /**
     * @brief Method returns connected list
     * @param profile : Connection profile
     * @return : List&lt;DeviceData&gt;
     */
    public List<DeviceData> getConnectedList(int profile) {
        TraceLog.entryLog();
        List<DeviceData> connectedList = getConnectedDeviceList(profile);
        TraceLog.exitLog();
        return connectedList;
    }

    /**
     *  @brief to get pairRequestAccept for pair request
     *  @param confirmation : boolean
     *  @exception RemoteException : to catch remote exception.
     */
    public void pairRequestAccept(boolean confirmation) {
        TraceLog.entryLog();
        TraceLog.log(String.valueOf(Log.INFO), "Pair confirmation status: " + confirmation);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_REQ_ACCEPT_CONFIRMATION, confirmation);
        if (mDevice != null) {
            mLastPairRequestedId = mDevice.getAddress();
            //calling the pairing confirmation function
            mDevice.setPairingConfirmation(confirmation);
            if (confirmation) {
                this.mBluetoothProxy.updatePairingConnectionStatus(mDevice.getAddress());
                mIsAddedDuringPairing = true;
                //CACDF-72877 : Pairing not happened due to auto-connection.
                this.mBluetoothProxy.setPairingProgressStatus(true);
                this.mBluetoothProxy.clearLastDisconnectionData();
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, " Device is empty");
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PAIR_REQ_ACCEPT_DEVICE_IS_NULL);
        }
        this.mBluetoothProxy.cancelAuthenticationWaitTimer();
        TraceLog.exitLog();
    }

    /**
     * @brief Intent filters are unregistered when not needed.
     */
    public void onDestroy() {
        TraceLog.entryLog();
        enableScanMode(false, false);
        mPhoneServiceInterface.onDestroy();
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to perform change the profile enable/disable status on the basis of deviceId
     *  @param deviceId : Device address from DeviceData
     *  @param profileType : Profile type of Device
     *  @param enableStatus : profile enabled or not
     *  @param isFromSettings : true is it is called from settings screen
     */
    public void performChangeProfileEnableStatus(String deviceId, int profileType, boolean enableStatus,
                                                  boolean isFromSettings) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + CPM_PROFILE_TYPE
                + profileType + CPM_ENB_STATUS + enableStatus + "], isFromSettings = [" + isFromSettings + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_CHANGE_PROFILE_ENABLE_STATUS_DEVICE, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_CHANGE_PROFILE_ENABLE_STATUS, new Integer[]{
            profileType, enableStatus ? 1 : 0, isFromSettings ? 1 : 0});
        DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
        // CACAQ-15570: Do not proceed unless there's actual change in settings value
        if (deviceData != null && enableStatus != DeviceUtility.isProfileEnabled(deviceData, profileType)) {
            updateProfileEnableStatus(deviceId, profileType, enableStatus, isFromSettings);
            deviceData.setProfileEnableStatus(profileType, enableStatus);
            //CACSS-10067 - Enable CP profile if HFP and A2DP enable status is false.
            if ((profileType == DeviceConstants.PROFILE_HFP || profileType == DeviceConstants.PROFILE_A2DP)
                    && !DeviceUtility.isProfileEnabled(deviceData, DeviceConstants.PROFILE_HFP)
                    && !DeviceUtility.isProfileEnabled(deviceData, DeviceConstants.PROFILE_A2DP)) {
                deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_CAR_PLAY, true);
            }

            switch (profileType) {
                case DeviceConstants.PROFILE_HFP:
                case DeviceConstants.PROFILE_A2DP:
                case DeviceConstants.PROFILE_AVRCP:
                case DeviceConstants.PROFILE_CAR_PLAY:
                case DeviceConstants.PROFILE_ANDROID_AUTO:
                    mDeviceListManager.setProfileEnableStatus(deviceId,
                            deviceData.getProfileEnableStatus());
                    break;
                default:
                    break;
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device Data"
                    + deviceData.toString());
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERF_CHNG_PRF_ENB_STS_DEV_DATA,
                    deviceData.toString());
            sPairedDeviceListMap.put(deviceId, deviceData);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_CHANGE_PROFILE_ENABLE_STATUS_UPDATED,
                    new Integer[]{profileType, enableStatus ? 1 : 0});
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Updated: profileType = ["
                    + profileType + CPM_ENB_STATUS + enableStatus + "]");
            notifyDeviceDataWhenChanged(deviceData);
        } else if (deviceData != null && !isFromSettings && enableStatus) {
            //CACDF-110713 : If request not from settings, active projection has to be disconnected
            switch (profileType) {
                case DeviceConstants.PROFILE_HFP:
                case DeviceConstants.PROFILE_A2DP:
                    //CACDF-110713 : If profile type HFP/BTSA and projection CP/AA active
                    //Then request to disconnect active projection
                    if (DeviceUtility.isConnected(deviceData, DeviceConstants.PROFILE_ANDROID_AUTO)) {
                        mProjectionProxy.addProjectionToQueue(deviceData, DeviceConstants.PROFILE_ANDROID_AUTO,
                                DeviceConstants.ConnectionState.DISCONNECTED,
                                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                                false, DeviceServiceConstants.CONST_EMPTY);
                    }
                    break;
                default:
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DIV_DATA_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERF_CHNG_PRF_ENB_STS_DEV_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform change the charge only mode of a device
     * @param deviceId : Device address from DeviceData
     * @param chargeOnlyMode : charge only mode / not
     * @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    public void performChangeChargeOnlyMode(String deviceId, boolean chargeOnlyMode, boolean isComFrmSettings) {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_COM_DEVICE, deviceId);
        new Thread(() ->
                performChargeOnlyModeUpdate(deviceId, chargeOnlyMode, isComFrmSettings)
        ).start();
    }

    /**
     * @brief Method to perform change the charge only mode of a device
     * @param deviceId : Device address from DeviceData
     * @param chargeOnlyMode : charge only mode / not
     * @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    private void performChargeOnlyModeUpdate(String deviceId, boolean chargeOnlyMode, boolean isComFrmSettings) {
        // Handle profile connections when changing charge only mode.
        updateChargeOnlyMode(deviceId, chargeOnlyMode, isComFrmSettings);
        // Set charge only mode to database, map and notify HMI.
        setChargeOnlyModeAndNotify(deviceId, chargeOnlyMode);
    }


    /**
     * @brief Method to clear DB resource.
     */
    public void releaseResources() {
        mDeviceListManager.releaseResources();
    }

    /**
     *  @brief Method to perform change the device connection status of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : phone connection status
     */
    public void performChangeDeviceConnectionStatus(String deviceId, boolean connectionStatus) {
        int functionState = connectionStatus ? DeviceConstants.ConnectionState.CONNECTED
                : DeviceConstants.ConnectionState.DISCONNECTED;


        addToExcludedList(deviceId, functionState);
        if (deviceId != null) {
            this.mBluetoothProxy.stopAutoConnectionAfterValidation();
            DeviceData deviceData = getDeviceData(deviceId);
            boolean hfpEnableStatus = false;
            boolean isAndroidAutoActive = false;
            if (deviceData != null) {
                HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
                if (profileEnableStatus != null) {
                    hfpEnableStatus = profileEnableStatus.get(DeviceConstants.PROFILE_HFP);
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "profileEnableStatus is null");
                }
                HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
                if (profileMap != null) {
                    isAndroidAutoActive = profileMap.get(DeviceConstants.PROFILE_ANDROID_AUTO)
                            != DeviceConstants.ConnectionState.DISCONNECTED;
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "profileMap is null");
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            }
            if (!connectionStatus) {

                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_PBAP) != functionState
                        && hfpEnableStatus) {
                    this.mBluetoothProxy.addDisconnectPbapToQueue(deviceId);
                }

                // CACAQ-15570: If HFP is connected, it should be disocnnected regardless of enable status as long as
                // AndroidAuto is not connected
                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_HFP) != functionState
                        && !isAndroidAutoActive) {
                    this.mBluetoothProxy.addDisconnectHfpToQueue(deviceId);
                }

                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_A2DP) != functionState) {
                    this.mBluetoothProxy.addDisconnectA2dpToQueue(deviceId);
                }

                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_AVRCP) != functionState) {
                    this.mBluetoothProxy.addDisconnectAvrcpToQueue(deviceId);
                }

                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_ANDROID_AUTO) != functionState) {
                    mProjectionProxy.addProjectionToQueue(deviceData, DeviceConstants.PROFILE_ANDROID_AUTO,
                            functionState, DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                            false, DeviceServiceConstants.CONST_EMPTY);
                }

                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_CAR_PLAY) != functionState) {
                    mProjectionProxy.addProjectionToQueue(deviceData, DeviceConstants.PROFILE_CAR_PLAY, functionState,
                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                            false, DeviceServiceConstants.CONST_EMPTY);
                }

                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_CAR_LIFE) != functionState) {
                    mProjectionProxy.addProjectionToQueue(deviceData, DeviceConstants.PROFILE_CAR_LIFE, functionState,
                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                            false, DeviceServiceConstants.CONST_EMPTY);
                }

            } else {
                setChargeOnlyModeAndNotify(deviceId, false);
                handleConnectPhone(deviceId);
                handleConnectBtsa(deviceId);
                handleConnectProjectionProfiles(deviceId);
            }
            this.mBluetoothProxy.setAutoConnection(false);
            startAutoConnection(DeviceConstants.PROFILE_HFP,
                    DeviceConstants.ConnectionState.DISCONNECTED);

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_ID_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_PERFORM_CHANGE_DEVICE_CONN_STATUS_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Sets the charge only mode status to DB and map
     * @param deviceId : Id of device
     * @param status : Enable status of Charge Only mode
     */
    private void setChargeOnlyModeAndNotify(String deviceId, boolean status) {
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null) {
            mDeviceListManager.setChargeOnlyMode(deviceId, status);
            deviceData.setChargeOnlyMode(status);
            sPairedDeviceListMap.put(deviceId, deviceData);
            notifyDeviceDataWhenChanged(deviceData);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
        }
    }

    /**
     * @brief Method to perform request to change Pbap connection of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : Pbap connection status
     */
    public void performRequestPbapConnectionChange(String deviceId, boolean connectionStatus) {
        this.mBluetoothProxy.performRequestPbapConnectionChange(deviceId, connectionStatus);
    }

    /**
     * @brief Method to set Auto Download status of a device
     * @param autoDownloadStatus : Auto Download Status status true/ false
     */
    public void setAutoDownloadStatus(boolean autoDownloadStatus) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_AUTO_DOWNLOAD_STATUS,
                autoDownloadStatus);
        mAutoDownload = autoDownloadStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to delete the paired device
     * @param deviceId : deviceId of a paired device
     */
    public void unPairDevice(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + "]");
        setLastRemovedDeviceId(deviceId);
        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
        checkProjectionAndProcessUnpairRequest(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Check active projection in device and disconnect it before deleting device
     * @param deviceId : DeviceId of device
     */
    private void checkProjectionAndProcessUnpairRequest(String deviceId) {
        boolean isProjectionStopRequested = false;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_PROJECTION_AND_PROCESS_UNPAIR_REQUEST, deviceId);
        if (deviceId != null && getDeviceData(deviceId) != null) {
            DeviceData deviceData = getDeviceData(deviceId);
            if (isProjectionActive(deviceId)) {
                int connectionManagerId = deviceData.getConnectionManagerDevId();
                int projectionStopOperation = mProjectionProxy.getProjectionStopOperation(deviceData);
                if (projectionStopOperation != DeviceServiceConstants.INVALID_OPERATION) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "active projection found, disconnecting "
                            + "projection");
                    //CACDF-73850 : Stop CL projection if CL supported device deleted.
                    //No need to update add device button if CL device deleted.
                    if (projectionStopOperation != DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE) {
                        updateAddDeviceButtonState(false);
                    }
                    if (mConnectionManager != null) {
                        mConnectionManager.requestProjectionByType(connectionManagerId, projectionStopOperation,
                                new StopProjectionAndRemoveCallback(connectionManagerId, projectionStopOperation));
                    }
                    isProjectionStopRequested = true;
                    mStopProjectionDeletedDeviceId = connectionManagerId;
                    notifyProjectionCapabilitiesChange(deviceData, projectionStopOperation, DeviceConstants
                            .ConnectionState.DISCONNECTED);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "No active projection for device, deleting"
                            + " device");
                }
            } else {
                // Projection not active
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId or deviceData is null");
        }
        if (!isProjectionStopRequested) {
            processUnPairRequest(deviceId);
        }
    }

    /**
     * @breaf : Method to process Unpair Request
     * @param deviceId : String  - id of device to be unpaired
     */
    private void processUnPairRequest(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROCESS_UNPAIR_REQUEST, deviceId);
        DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            BluetoothDevice device = this.mBluetoothProxy.getDeviceFromId(deviceId);
            if (((supportingProfiles != null)
                    && (supportingProfiles.contains(DeviceConstants.PROFILE_HFP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_MAP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_PBAP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_A2DP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_AVRCP)))
                    || this.mBluetoothProxy.checkDeviceInAndroidFw(deviceId)) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BT supporting profile found,"
                        + " unPairing device");
                if (device != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_DELETE_DEVICE_FRM_UNPAIR);
                    mBluetoothProxy.removeDeviceFromHfpMap(device.getAddress());
                    deleteDevice(device);
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_BT_DEV_NULL);
                    sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_PROCESS_UNPAIR_REQUEST_BT_DEVICE_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "no bt supporting profile,"
                        + " deleting device");
                deleteDeviceAndNotify(deviceId, false);

                //Fix for CACDF-93559
                if (mCurrentDeletedDevice != null && mCurrentDeletedDevice.equals(deviceId)) {
                    mCurrentDeletedDevice = null;
                    processPendingDeletion();
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_PROCESS_UNPAIR_REQUEST_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief update the phone charge only mode
     * @param deviceId : Device address
     * @param chargeOnlyMode : phone charge only or not
     * @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    private void updateChargeOnlyMode(String deviceId, boolean chargeOnlyMode, boolean isComFrmSettings) {
        TraceLog.entryLog();
        if (deviceId != null) {
            this.mBluetoothProxy.stopAutoConnectionAfterValidation();

            if (chargeOnlyMode) {
                //If user manually request a connection, mIsPreviousConnectionLost status should be cleared.
                this.mBluetoothProxy.addDisconnectPbapToQueue(deviceId);
                this.mBluetoothProxy.addDisconnectHfpToQueue(deviceId);
                this.mBluetoothProxy.addDisconnectA2dpToQueue(deviceId);
                this.mBluetoothProxy.addDisconnectAvrcpToQueue(deviceId);
                DeviceData deviceData = getDeviceData(deviceId);
                if (deviceData != null) {
                    int profileType = DeviceUtility.getProjectionProfile(deviceData);
                    if (profileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                        mProjectionProxy.addProjectionToQueue(deviceData, profileType,
                                DeviceConstants.ConnectionState.DISCONNECTED,
                                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false,
                                DeviceServiceConstants.CONST_EMPTY);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Disconnect projection profile :"
                                + profileType + " deviceId : " + deviceId);
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                }

            } else {
                if (sPairedDeviceListMap.getDeviceData(deviceId).getProfileEnableStatus()
                        .get(DeviceConstants.PROFILE_HFP)) {
                    //CACDF-46042 - hfp not connected when projection is active
                    //CACDF-103035 - Connection request triggers only when COM selected from settings.
                    if (!isComFrmSettings && !this.mBluetoothProxy.isMaximumHfpConnected()
                            && !isAnyProjectionActive()) {
                        this.mBluetoothProxy.addConnectHfpToQueue(deviceId, false);
                        this.mBluetoothProxy.clearLastDisconnectionData();
                    }
                }
                if (sPairedDeviceListMap.getDeviceData(deviceId).getProfileEnableStatus()
                        .get(DeviceConstants.PROFILE_A2DP)) {
                    //CACDF-46042 - a2dp not connected when projection is active in same device
                    //              or 2.ghz Wifi CP is active.
                    //CACDF-103035 - Connection request triggers only when COM selected from settings.
                    if (!isComFrmSettings && !this.mBluetoothProxy.isMaximumBtsaConnected()
                            && !isWirelessCpWifeModeSupportedDeviceActive()
                            && !isProjectionActive(deviceId)) {
                        this.mBluetoothProxy.addConnectA2dpToQueue(deviceId, false);
                        this.mBluetoothProxy.addConnectAvrcpToQueue(deviceId, false);
                    }
                } else {
                    // do nothing
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "phoneStatus false");
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDATECOM_PH_STS_FALSE,
                            "DevConnMgrService ConnPolicyMgr updateChargeOnlyMode phoneStatus false");
                }
            }
            this.mBluetoothProxy.setAutoConnection(false);
            startAutoConnection(DeviceConstants.PROFILE_HFP,
                    DeviceConstants.ConnectionState.DISCONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief update the profile enable status
     * @param deviceId : Device address
     *  @param profileType : Profile type of Device
     *  @param enableStatus : profile enabled or not
     *  @param isFromSettings : true is it is called from settings screen
     */
    private void updateProfileEnableStatus(String deviceId, int profileType, boolean enableStatus,
                                           boolean isFromSettings) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + CPM_PROFILE_TYPE
                + profileType + CPM_ENB_STATUS + enableStatus + "], isFromSettings = [" + isFromSettings + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_PROFILE_ENABLE_STATUS,
                new Integer[]{profileType, enableStatus ? 1 : 0, isFromSettings ? 1 : 0});
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceId != null) {
            if (enableStatus) {

                switch (profileType) {
                    case DeviceConstants.PROFILE_HFP:
                    case DeviceConstants.PROFILE_A2DP:
                        // CACAQ-15570: If projection profile is already disabled, do not disable/diconnect them
                        //CACDF-110713 : If profile type HFP/BTSA and request not made from settings
                        //Then request to disconnect active projection
                        if (!isFromSettings || DeviceUtility.isProfileEnabled(
                                deviceData, DeviceConstants.PROFILE_CAR_PLAY)
                                || DeviceUtility.isProfileEnabled(deviceData, DeviceConstants.PROFILE_ANDROID_AUTO)) {
                            disableOtherProjectionProfiles(deviceId, profileType, isFromSettings);
                        } else {
                            // If projection profile is already disabled, do not disable/disconnect them
                        }
                        // CACAQ-15570: When enabling HFP or A2DP, the other one should be checked for disabled status
                        // and disconnected accordignly.
                        int profileToCheck = (profileType == DeviceConstants.PROFILE_HFP
                                ? DeviceConstants.PROFILE_A2DP : DeviceConstants.PROFILE_HFP);
                        checkAndDisconnectDisabledBtProfile(deviceData, profileToCheck);
                        break;

                    case DeviceConstants.PROFILE_CAR_PLAY:
                        this.mBluetoothProxy.disablePhoneProfiles(deviceId, isFromSettings, profileType);
                        disableOtherProjectionProfiles(deviceId, profileType, isFromSettings);
                        break;

                    // CACAQ-4938: Do not disconnect HFP when enabling AA
                    case DeviceConstants.PROFILE_ANDROID_AUTO:
                        disableOtherProjectionProfiles(deviceId, profileType, isFromSettings);
                        this.mBluetoothProxy.disablePhoneProfiles(deviceId, false, profileType);
                        break;

                    default:
                        break;
                }

            } else {
                switch (profileType) {
                    case DeviceConstants.PROFILE_HFP:
                        this.mBluetoothProxy.addDisconnectPbapToQueue(deviceId);
                        this.mBluetoothProxy.addDisconnectHfpToQueue(deviceId);
                        break;
                    case DeviceConstants.PROFILE_A2DP:
                        this.mBluetoothProxy.addDisconnectA2dpToQueue(deviceId);
                        this.mBluetoothProxy.addDisconnectAvrcpToQueue(deviceId);
                        break;
                    case DeviceConstants.PROFILE_ANDROID_AUTO:
                        mProjectionProxy.addProjectionToQueue(deviceData, profileType,
                                DeviceConstants.ConnectionState.DISCONNECTED,
                                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                                false, DeviceServiceConstants.CONST_EMPTY);
                        this.mBluetoothProxy.disconnectHfp(deviceId, deviceData);
                        //CACDF-48780 : reset last active projection.
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "updateProfileEnableStatus: setLastActiveProjectionDevice reset");
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_LAST_PROJECTION_VALUE_RESET);
                        mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
                        break;
                    case DeviceConstants.PROFILE_CAR_PLAY:
                        mProjectionProxy.addProjectionToQueue(deviceData, profileType,
                                DeviceConstants.ConnectionState.DISCONNECTED,
                                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                                false, DeviceServiceConstants.CONST_EMPTY);
                        //CACDF-48780 : reset last active projection.
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "updateProfileEnableStatus: setLastActiveProjectionDevice reset");
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_LAST_PROJECTION_VALUE_RESET);
                        mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
                        // CACAQ-15570: If CarPlay is disabled from DM settings, HFP/A2DP should be disconnected if
                        // they are disabled
                        if (isFromSettings) {
                            checkAndDisconnectDisabledBtProfile(deviceData, DeviceConstants.PROFILE_HFP);
                            checkAndDisconnectDisabledBtProfile(deviceData, DeviceConstants.PROFILE_A2DP);
                        } else {
                            // Ignore auto changes
                        }
                        break;

                    default:
                        break;
                }

            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_ID_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_UPDATE_PROFILE_ENABLE_STATUS_DEVICE_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief CACAQ-15570: When HFP/A2DP is in disabled/connected state, and user change enable settings for any of
     *        these profiles, then connection status should be changed to match the enable settings for both profiles.
     * @param deviceData : Instance of DeviceData
     * @param profileType : Profile type to check
     */
    private void checkAndDisconnectDisabledBtProfile(DeviceData deviceData, int profileType) {
        String params = LOG_PARAM_PROFILE_NAME + profileType;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_AND_DISCONNECT_DISABLED_BT_PROFILE, params);
        if (deviceData != null) {
            if (DeviceUtility.isConnected(deviceData, profileType)
                    && !DeviceUtility.isProfileEnabled(deviceData, profileType)) {
                String deviceId = deviceData.getDeviceId();
                if (profileType == DeviceConstants.PROFILE_HFP) {
                    this.mBluetoothProxy.addDisconnectHfpToQueue(deviceId);
                } else if (profileType == DeviceConstants.PROFILE_A2DP) {
                    this.mBluetoothProxy.addDisconnectA2dpToQueue(deviceId);
                    this.mBluetoothProxy.addDisconnectAvrcpToQueue(deviceId);
                } else {
                    // Do not check for other profiles
                }
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_CHECK_AND_DISCONNECT_DISABLED_BT_PROFILE, LOG_NULL_DEVICE);
        }
    }

    /**
     * @brief Method to disable other projection profiles other than the given profiles
     * @param deviceId : address of a device
     * @param profileType : Profile type of a device
     * @param isFromSettings : true is it is called from settings screen
     */
    private void disableOtherProjectionProfiles(String deviceId, int profileType, boolean isFromSettings) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                CPM_DEV_ID_VAL + deviceId + CPM_PROFILE_TYPE + profileType + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_DISABLE_OTHER_PROJECTION_PROFILE, profileType + "-" + deviceId
                + " isFromSettings " + isFromSettings);
        DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            if (profileType != DeviceConstants.PROFILE_CAR_PLAY) {
                if (DeviceUtility.isConnected(deviceData, DeviceConstants.PROFILE_CAR_PLAY)) {
                    mProjectionProxy.addProjectionToQueue(deviceData, DeviceConstants.PROFILE_CAR_PLAY,
                            DeviceConstants.ConnectionState.DISCONNECTED,
                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                            false, DeviceServiceConstants.CONST_EMPTY);
                } else {
                    // Do not queue disconnection if not active
                }
                deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_CAR_PLAY,
                        false);
            }
            boolean aaEnableStatus = deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_ANDROID_AUTO);
            if (profileType != DeviceConstants.PROFILE_ANDROID_AUTO) {
                if (DeviceUtility.isConnected(deviceData, DeviceConstants.PROFILE_ANDROID_AUTO)) {
                    mProjectionProxy.addProjectionToQueue(deviceData, DeviceConstants.PROFILE_ANDROID_AUTO,
                            DeviceConstants.ConnectionState.DISCONNECTED,
                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                            false, DeviceServiceConstants.CONST_EMPTY);
                } else {
                    // Do not queue disconnection if not active
                }
                deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_ANDROID_AUTO,
                        false);
            }
            // CACAQ-6431: HFP is not getting disconnected when selecting BTSA icon click after disconnecting AA
            boolean hfpEnableStatus = deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_HFP);
            if ((profileType != DeviceConstants.PROFILE_ANDROID_AUTO || isFromSettings)
                    && profileType != DeviceConstants.PROFILE_HFP && !(hfpEnableStatus || aaEnableStatus)) {
                // CACDF-129539 : Do not disconnect HFP when click on AA projection icon
                mProjectionProxy.addProjectionToQueue(deviceData, DeviceConstants.PROFILE_HFP,
                        DeviceConstants.ConnectionState.DISCONNECTED,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                        false, DeviceServiceConstants.CONST_EMPTY);
            }
            // When disabling projection profiles, reset auto-connection variable also.
            if (!isProjectionActiveInOtherDevice(deviceId)) {
                mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
            }
            sPairedDeviceListMap.put(deviceId, deviceData);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "CPM disableOtherProjectionProfiles deviceData is null");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to check the device connection status of a device
     * @param deviceId : Device address
     */
    private void handleConnectPhone(String deviceId) {
        DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            boolean enableStatus = deviceData.getProfileEnableStatus()
                    .get(DeviceConstants.PROFILE_HFP);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_PHONE_ENABLE_STATUS,
                    enableStatus);

            if (enableStatus) {
                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_HFP)
                        != DeviceConstants.ConnectionState.CONNECTED) {
                    this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                    this.mProjectionProxy.stopActiveProjection();
                    this.mBluetoothProxy.addConnectHfpToQueue(deviceId, true);
                    this.mBluetoothProxy.clearLastDisconnectionData();
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_ENABLE_STATUS + enableStatus);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DIV_DATA_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_HANDLE_CONNECT_PHONE_DEVICE_DATA_NULL);
        }
    }

    /**
     * @brief Method to check the device connection status of a device
     * @param deviceId : Device address
     */
    private void handleConnectBtsa(String deviceId) {
        DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            boolean enableStatus = deviceData.getProfileEnableStatus()
                    .get(DeviceConstants.PROFILE_A2DP);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_BTSA_ENABLE_STATUS,
                    enableStatus);
            if (enableStatus) {
                if (getConnectionStatus(deviceId, DeviceConstants.PROFILE_A2DP)
                        != DeviceConstants.ConnectionState.CONNECTED) {
                    this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                    this.mProjectionProxy.stopActiveProjection();
                    this.mBluetoothProxy.addConnectA2dpToQueue(deviceId, true);
                    this.mBluetoothProxy.addConnectAvrcpToQueue(deviceId, true);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_ENABLE_STATUS + enableStatus);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CPM_DIV_DATA_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_BTSA_DEVICE_DATA_NULL);
        }
    }

    /**
     * @brief Method to handle 'Connect' button click of device for projection
     * @param deviceId : Device address
     */
    private void handleConnectProjectionProfiles(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId + "]");
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null) {
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            int profile = mProjectionProxy.getEnabledProjectionProfileFromDevice(deviceId);
            if (profile != DeviceServiceConstants.INVALID_OPERATION) {
                if (mDeviceManagerAsyncCallImpl != null) {
                    mDeviceManagerAsyncCallImpl.startProjectionWithId(connectionManagerId, profile);
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "connectProjectionProfile :"
                            + CPM_DMACI_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "no enabled projection profile");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DIV_DATA_NULL);

            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_PROJECTION_PROFILES_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for performing set Global DND status
     * @param dndStatus : DND status
     * @throws RemoteException : To catch remote exception.
     */
    public void performSetGlobalDndStatus(boolean dndStatus) {
        mGlobalDndStatus = dndStatus;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Global DND status "
                + mGlobalDndStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERF_SET_GBL_DND_STATUS,
                mGlobalDndStatus,
                "DevConnMgrService ConnPolicyMgr performSetGlobalDndStatus mGlobalDndStatus " + mGlobalDndStatus);
        setPairedDevicesDndStatus(mGlobalDndStatus);
        mEventProducer.notifyGlobalDndStatusChanged(isAnyProjectionActive(), mGlobalDndStatus);
    }

    /**
     * @brief Method to perform set device DND status
     * @param deviceId : Device address
     * @param dndStatus : DND status
     * @throws RemoteException : To catch remote exception.
     */
    public void performSetDndStatus(@Nullable String deviceId, boolean dndStatus) {
        if (!sPairedDeviceListMap.isEmpty() && deviceId != null) {
            DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
            if (deviceData != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "CPM_Per_Device_DeviceId: " + deviceId + " Status: " + dndStatus);
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_PER_DEVICE_DND_SET_DEVICE,
                        "DeviceId: " + deviceId, " Status: " + dndStatus);
                deviceData.setDndStatus(dndStatus);
                sPairedDeviceListMap.put(deviceId, deviceData);
                notifyDeviceDataWhenChanged(deviceData);
                //CACDF-140243 : Update Global DND upon per device DND status change
                mEventProducer.updateGlobalDndUponPerDevice();
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device Data is null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_DND_STATUS_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.INFO, DeviceServiceConstants.TAG, "DeviceData List :"
                    + sPairedDeviceListMap + ",DeviceId :" + deviceId);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_DND_STATUS_DEVICE_DATA_LIST_EMPTY_OR_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Method to perform set auto reply status of device
     * @param deviceId : Device address
     * @param autoReplyStatus : Auto reply status
     * @throws RemoteException : To catch remote exception.
     */
    public void performSetAutoReplyStatus(@Nullable String deviceId, boolean autoReplyStatus) {
        if (!sPairedDeviceListMap.isEmpty() && deviceId != null) {
            DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
            if (deviceData != null) {
                mDeviceListManager.setDndAutoReplyStatus(deviceId, autoReplyStatus);
                deviceData.setAutoReplyStatus(autoReplyStatus);
                sPairedDeviceListMap.put(deviceId, deviceData);
                notifyDeviceDataWhenChanged(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device Data is null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_STATUS_DEVICE_DATA_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_PDL_MAP
                    + sPairedDeviceListMap + CPM_DEV_ID + deviceId);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_STATUS_PAIRED_DEVICE_LIST_MAP_EMPTY_OR_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Method to perform set auto reply option
     * @param deviceId : Device address
     * @param autoReplyOption : Auto reply option
     * @throws RemoteException : To catch remote exception.
     */
    public void performSetAutoReplyType(@Nullable String deviceId, int autoReplyOption) {
        if (!sPairedDeviceListMap.isEmpty() && deviceId != null) {
            DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
            if (deviceData != null) {
                mDeviceListManager.setDndAutoReplyOption(deviceId, autoReplyOption);
                deviceData.setAutoReplyOption(autoReplyOption);
                sPairedDeviceListMap.put(deviceId, deviceData);
                notifyDeviceDataWhenChanged(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceData :is null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_TYPE_DEVICE_DATA_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_PDL_MAP
                    + sPairedDeviceListMap + CPM_DEV_ID + deviceId);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_TYPE_PAIRED_DEVICE_LIST_MAP_EMPTY_OR_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Method to set auto reply message option
     * @param deviceId : Device address
     * @param autoReplyMsgOption : Auto reply message option
     * @throws RemoteException : To catch remote exception.
     */
    public void setAutoReplyMsgOptionStatus(@Nullable String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        new Thread(() ->
            performSetAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOption)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform set auto reply message option
     * @param deviceId : Device address
     * @param autoReplyMsgOption : Auto reply message option
     * @throws RemoteException : To catch remote exception.
     */
    public void performSetAutoReplyMsgOptionStatus(@Nullable String deviceId, int autoReplyMsgOption) {
        if (!sPairedDeviceListMap.isEmpty() && deviceId != null) {

            DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
            if (deviceData != null) {
                mDeviceListManager.setDndAutoReplyMsgOption(deviceId, autoReplyMsgOption);
                deviceData.setAutoReplyMsgOption(autoReplyMsgOption);
                sPairedDeviceListMap.put(deviceId, deviceData);
                notifyDeviceDataWhenChanged(deviceData);

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Auto reply message option:"
                        + autoReplyMsgOption);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_PERFSETAUTORPLYMSGOPTSTS_MSG_OPT,
                        autoReplyMsgOption,
                        "DevConnMgrService ConnPolicyMgr performSetAutoReplyMsgOptionStatus Auto reply msg option : "
                                + autoReplyMsgOption);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceData : is null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONN_POLICY_MGR_PERFSETAUTORPLYMSGOPTSTS_DEVICE_DATA_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_PDL_MAP
                    + sPairedDeviceListMap + CPM_DEV_ID + deviceId);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_PERFSETAUTORPLYMSGOPTSTS_PAIRED_LIST_MAP_EMPTY_OR_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Method for get global DND status
     * @return boolean : DND status
     * @throws RemoteException : To catch remote exception
     */
    public boolean getGlobalDndStatus() {
        return mGlobalDndStatus;
    }

    /**
     * @brief Method for set Global DND status
     * @param dndStatus : DND status
     * @throws RemoteException : To catch remote exception.
     */
    public void setGlobalDndStatus(boolean dndStatus) {
        TraceLog.entryLog();
        new Thread(() ->
            performSetGlobalDndStatus(dndStatus)

        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set per device DND status
     */
    private void setPairedDevicesDndStatus(boolean dndStatus) {
        TraceLog.entryLog();
        if (!sPairedDeviceListMap.isEmpty()) {
            for (Map.Entry<String, DeviceData> dataEntry : sPairedDeviceListMap.entrySet()) {
                DeviceData deviceData = sPairedDeviceListMap.getDeviceData(dataEntry.getKey());
                if (deviceData != null) {
                    deviceData.setDndStatus(dndStatus);
                    sPairedDeviceListMap.put(dataEntry.getKey(), deviceData);
                    notifyDeviceDataWhenChanged(deviceData);
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceData is null :");
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONN_POLICY_MGR_SET_PAIRED_DEVICES_DND_STATUS_DEVICE_DATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_PDL_MAP
                    + sPairedDeviceListMap);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_SET_PAIRED_DEVICES_DND_STATUS_PAIRED_DEVICE_LIST_MAP_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the supporting profiles of a device
     * @param bluetoothDevice : BluetoothDevice
     */
    private void updateSupportedProfiles(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        if (bluetoothDevice != null) {
            List<Integer> supportedProfileList = this.mBluetoothProxy.getSupportingProfiles(bluetoothDevice);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "supportedProfileList: " + supportedProfileList.toString());
            DeviceData deviceData = getDeviceDataFromDeviceListMap(bluetoothDevice);
            if (deviceData != null) {
                if (!supportedProfileList.isEmpty()) {
                    List<Integer> supportedProfilesFromDb = mDeviceListManager
                            .getSupportedProfiles(deviceData.getDeviceId());
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "supportedProfilesFromDb: "
                                    + supportedProfilesFromDb.toString());
                    if (supportedProfilesFromDb.isEmpty()
                            || !supportedProfilesFromDb.contains(DeviceConstants.PROFILE_HFP)) {
                        if (supportedProfileList.contains(DeviceConstants.PROFILE_HFP)
                                && !mProjectionProxy.isProjectionEnabled(deviceData)) {
                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
                            TraceLog.log("setProfileEnableStatus - HFP - " + true);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROFS_HFP_EN_STS,
                                    true,
                                    CPM_DMS_USP
                                            + "setProfileEnableStatus - HFP - true");
                        }
                    } else {
                        boolean profileHfpStatus = (mDeviceListManager.getProfileEnableStatus(deviceData
                                .getDeviceId())).get(DeviceConstants.PROFILE_HFP);
                        TraceLog.log("setProfileEnableStatus - HFP - else -"
                                + profileHfpStatus);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROFS_HFP_EN_STSFRMDB,
                                profileHfpStatus,
                                CPM_DMS_USP
                                        + "setProfileEnableStatus - HFP - " + profileHfpStatus);
                        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP,
                                (mDeviceListManager.getProfileEnableStatus(deviceData
                                        .getDeviceId())).get(DeviceConstants.PROFILE_HFP));
                    }

                    if (supportedProfilesFromDb.isEmpty()
                            || !supportedProfilesFromDb.contains(DeviceConstants.PROFILE_A2DP)) {
                        if (supportedProfileList.contains(DeviceConstants.PROFILE_A2DP)
                                && !mProjectionProxy.isProjectionEnabled(deviceData)) {
                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP, true);
                            TraceLog.log("setProfileEnableStatus - A2DP - " + true);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROFS_A2DP_EN_STS,
                                    true,
                                    CPM_DMS_USP
                                            + "setProfileEnableStatus - A2DP - true");
                        }
                    } else {
                        boolean profileA2dpStatus = (mDeviceListManager
                                .getProfileEnableStatus(deviceData.getDeviceId()))
                                .get(DeviceConstants.PROFILE_A2DP);
                        TraceLog.log("setProfileEnableStatus - A2DP - else -"
                                + (mDeviceListManager.getProfileEnableStatus(deviceData
                                .getDeviceId())).get(DeviceConstants.PROFILE_A2DP));
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROF_A2DP_EN_STSFRMDB,
                                profileA2dpStatus,
                                CPM_DMS_USP
                                        + "setProfileEnableStatus - A2DP - " + profileA2dpStatus);
                        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP,
                                (mDeviceListManager.getProfileEnableStatus(deviceData
                                        .getDeviceId())).get(DeviceConstants.PROFILE_A2DP));
                    }
                    mDeviceListManager
                            .setSupportedProfiles(deviceData.getDeviceId(), supportedProfileList);
                    mDeviceListManager.setProfileEnableStatus(deviceData.getDeviceId(),
                            deviceData.getProfileEnableStatus());
                    deviceData.setSupportingProfiles(supportedProfileList);


                    sPairedDeviceListMap.put(bluetoothDevice.getAddress(), deviceData);
                    notifyDeviceDataWhenChanged(deviceData);
                    mEventProducer.notifySupportedProfilesChanged(deviceData);

                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "SupportedProfiles : "
                            + supportedProfileList.size());
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDATE_SUPPRTD_PROFILES_SIZE,
                            supportedProfileList.size());
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "SupportedProfiles : "
                            + supportedProfileList);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_UPDATE_SUPPRTD_PROFILES_LIST_EMPTY);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_UPDATE_SUPPRTD_PROFILES_DEVICE_DATA_NULL);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_BLUETOOTH_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace connected device during pairing or function icon press.
     * @param deviceIdToDisconnect : Device id which needs to be disconnected
     * @param deviceIdToConnect : Device id which needs to be connected
     */
    private void replaceHfpConnectedDevice(String deviceIdToDisconnect, String deviceIdToConnect) {
        TraceLog.entryLog();
        this.mBluetoothProxy.stopAutoConnectionAfterValidation();

        if (deviceIdToDisconnect != null && !deviceIdToDisconnect.isEmpty()) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "deviceIdToDisconnect : " + deviceIdToDisconnect);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_DISCONN,
                    deviceIdToDisconnect,
                    "DevConnMgrService ConnPolicyMgr replaceHfpConnectedDevice deviceIdToDisconnect : "
                            + deviceIdToDisconnect);
            if (getConnectionStatus(deviceIdToDisconnect, DeviceConstants.PROFILE_PBAP)
                    != DeviceConstants.ConnectionState.DISCONNECTED) {
                this.mBluetoothProxy.addDisconnectPbapToQueue(deviceIdToDisconnect);
            }
            if (getConnectionStatus(deviceIdToDisconnect, DeviceConstants.PROFILE_HFP)
                    != DeviceConstants.ConnectionState.DISCONNECTED) {
                this.mBluetoothProxy.addDisconnectHfpToQueue(deviceIdToDisconnect);
            }
            DeviceData deviceToDisconnect = getDeviceData(deviceIdToDisconnect);
            if (getConnectionStatus(deviceIdToDisconnect, DeviceConstants.PROFILE_CAR_PLAY)
                    != DeviceConstants.ConnectionState.DISCONNECTED) {
                stopProjection(deviceToDisconnect, DeviceConstants.PROFILE_CAR_PLAY);
            }
            if (getConnectionStatus(deviceIdToDisconnect, DeviceConstants.PROFILE_ANDROID_AUTO)
                    != DeviceConstants.ConnectionState.DISCONNECTED) {
                stopProjection(deviceToDisconnect, DeviceConstants.PROFILE_ANDROID_AUTO);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceId To Connect is null or empty");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_CONNECT_IS_NULL);
        }


        if (deviceIdToConnect != null && !deviceIdToConnect.isEmpty()) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "deviceIdToConnect : " + deviceIdToConnect);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_CONNECT,
                    deviceIdToConnect);

            if (getConnectionStatus(deviceIdToConnect, DeviceConstants.PROFILE_HFP)
                    != DeviceConstants.ConnectionState.CONNECTED) {
                this.mBluetoothProxy.addConnectHfpToQueue(deviceIdToConnect, true);
                //CACDF-48780 : reset last active projection.
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "replaceHfpConnectedDevice: setLastActiveProjectionDevice reset");
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_LAST_PROJECTION_VALUE_RESET);
                mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceId To Disconnect is null or empty");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_DISCONNECT_IS_EMPTY);
        }

        this.mBluetoothProxy.setAutoConnection(false);
        startAutoConnection(DeviceConstants.PROFILE_HFP,
                DeviceConstants.ConnectionState.DISCONNECTED);

        TraceLog.exitLog();
    }

    /**
     * @brief This method used get the least used device Id
     * @return String : Contains the least used deviceId
     */
    public String getLeastUsedDevice() {
        TraceLog.entryLog();
        String deviceId = null;
        if (checkMaxDeviceCountReached()) {
            List<String> sortedDeviceList = getSortedDeviceList();
            if (sortedDeviceList != null
                    && sortedDeviceList.size()
                    > (getMaxDeviceCount() - DeviceServiceConstants.INDEX_ONE)) {
                //CACDF-15287:Display last device in sorted device list in PU0064 popup
                deviceId = sortedDeviceList.get(sortedDeviceList.size() - DeviceServiceConstants.INDEX_ONE);
                setLastRemovedDeviceId(deviceId);
            }

        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Store last removed deviceId to process device deletion
     * @param deviceId : Id of device
     */
    private void setLastRemovedDeviceId(String deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_SET_LAST_REMOVED_DEVICE_ID, "" + deviceId);
        mLastRemovedDeviceId = deviceId;
    }

    /**
     * @brief This method will remove the least used device from the Db
     */
    private void removeLeastUsedDevice(@NonNull String leastUsedDevice) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_REMOVE_LEAST_USED_DEVICE,
                leastUsedDevice);
        DeviceData deviceData = getDeviceData(leastUsedDevice);
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "removeLeastUsedDevice DeviceData : "
                    + deviceData.toString());
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_REMOVE_LEAST_USED_DEVICE_DEVICE_DATA,
                    deviceData.toString());
            if (checkDeviceBtSupport(leastUsedDevice)) {
                //If device has Bt support the device should be unpaired.
                processUnPairRequest(leastUsedDevice);
            } else {
                //If device doesn't support Bt then it -
                // - should be removed only from the DB.
                deleteDeviceAndNotify(leastUsedDevice, true);
            }
            mEventProducer.notifyDeviceDeletion(leastUsedDevice, true, deviceData);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will check if the device list reached maximum count
     * @return boolean : true - maximum count reached else return false
     */
    private boolean checkMaxDeviceCountReached() {
        TraceLog.entryLog();
        List<String> sortedDeviceList = getSortedDeviceList();
        boolean isMaxCountReached = false;
        if (sortedDeviceList != null) {
            isMaxCountReached = (sortedDeviceList.size() >= getMaxDeviceCount());
        }
        TraceLog.log(DeviceServiceConstants.TAG, "isMaxCountReached - " + isMaxCountReached);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHECK_MAX_DEVICE_COUNT_REACHED,
                isMaxCountReached);
        TraceLog.exitLog();
        return isMaxCountReached;

    }

    /**
     * @brief This method will set the last active state
     * @param deviceId : Device Id of the device
     * @param profile : profile of connected/disconnected device
     * @param state : int - Active state
     */
    public void setLastActiveState(String deviceId, int profile, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId
                + CPM_VAL_PROFILE + profile + "], state = [" + state + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_LAST_ACTIVE_STATE_DEVICE, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_LAST_ACTIVE_STATE,
                new Integer[]{profile, state});
        DeviceData deviceData = getDeviceData(deviceId);
        boolean ignitionStatusOn = isIgnitionStatusOn();
        if (ignitionStatusOn && (!isAnyProjectionActive() || mProjectionProxy.isProjectionProfile(profile)
                || mProjectionProxy.isAndroidAutoDevice(deviceData, profile))
                && profile != DeviceConstants.PROFILE_CAR_LIFE) {
            mDeviceListManager.setLastActiveState(deviceId, profile, state);
        }
        if (mConnectionManager != null && ignitionStatusOn) {
            try {
                if (deviceData != null) {
                    int connectionMangerDevId = deviceData.getConnectionManagerDevId();
                    int connectionType = mConnectionManager.getConnectionTypeFromDeviceId(connectionMangerDevId);
                    String currentActiveCapability = DeviceInformation.DeviceCapability.CAP_INVALID;
                    if (mPersonalAccountManager != null) {
                        if (mProjectionProxy.isProjectionProfile(profile)
                                && profile != DeviceConstants.PROFILE_CAR_LIFE) {
                            currentActiveCapability = mConnectionManager.getActiveCapability(connectionMangerDevId);
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "currentActiveCapability = "
                                    + currentActiveCapability);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_SET_LAST_ACTIVE_STATE_CAPABILITY,
                                    currentActiveCapability);
                            if (state == DeviceConstants.ConnectionState.CONNECTED) {
                                // Set last active state
                                mPersonalAccountManager.setLastActiveState(connectionMangerDevId,
                                        profile, state, connectionType, currentActiveCapability);
                            // CACDF-109253 : Don't clear last active on CP disconnection.
                            } else if (!(profile == DeviceConstants.PROFILE_CAR_PLAY
                                        && state == DeviceConstants.ConnectionState.DISCONNECTED)) {
                                clearLastActiveState();
                            } else {
                                //Do nothing
                            }
                        } else {
                            Map<String, Object> mapLastActiveDevice = mPersonalAccountManager.getLastActiveState();
                            if ((mapLastActiveDevice.isEmpty() || !isAnyProjectionActive(mapLastActiveDevice))
                                    && profile != DeviceConstants.PROFILE_CAR_LIFE) {
                                mPersonalAccountManager.setLastActiveState(connectionMangerDevId,
                                        profile, state, connectionType, currentActiveCapability);
                            }

                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                }
            } catch (JSONException jsonException) {
                TraceLog.exceptionLog("Exception in setLastActiveState ",
                        jsonException);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Clear last active state data
     */
    private void clearLastActiveState() {
        if (mPersonalAccountManager != null) {
            mPersonalAccountManager.clearLastActiveState();
        } else {
            TraceLog.log(Log.ERROR, DeviceServiceConstants.TAG, "mPersonalAccountManager is null");
        }
    }

    /**
     * @brief Method used to get global dndn status
     * @return boolean : Status
     */
    @Override
    public boolean getGlobalDndStatusForDevice() {
        return mGlobalDndStatus;
    }

    /**
     * @brief Method used to start projection with deviceId
     * @param deviceId : device id
     * @param profile : profile type
     */
    @Override
    public void startProjectionWithId(int deviceId, int profile) {
        TraceLog.entryLog();
        if (mDeviceManagerAsyncCallImpl != null) {
            mDeviceManagerAsyncCallImpl.startProjectionWithId(deviceId, profile);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "startProjectionWithId:"
                    + CPM_DMACI_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI about USB device attachment
     * @param deviceData : Instance of DeviceData
     */
    @Override
    public void notifyUsbDeviceAttached(DeviceData deviceData) {
        if (deviceData != null) {
            mEventProducer.notifyUsbDeviceAttached(deviceData);
        }
    }

    /**
     * @brief Method invoked when Projection starts on a connected device.
     * @param connectionManagerId : Device connectionManager id
     * @param activeCapabilities : Projection Mode Active Capabilities
     * @param status : Status
     * @param lastActiveCapability : Last active Capability
     * @param type : Projection type.
     */
    @Override
    public void onProjectionModeActiveCapabilitiesChanged(int connectionManagerId,
                                                          Set<String> activeCapabilities, int status,
                                                          String lastActiveCapability, String type) {
        TraceLog.entryLog();
        if (activeCapabilities != null) {
            if (status != Constants.SUCCESS_STATUS && mProjectionProxy.getLastActiveProjectionDevice()
                    != DeviceServiceConstants.INDEX_MINUS_TWO
                    && !DeviceServiceConstants.ProjectionType.WIRELESS.equals(type)) {
                // Set projection devices as out of scope for auto connection
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId " + connectionManagerId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mLastActiveProjectionDevice "
                    + mProjectionProxy.getLastActiveProjectionDevice());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "lastActiveCapability " + lastActiveCapability);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_PROJCTIONMODE_ACTIVE_CAPABILITY_CHANGE,
                    connectionManagerId, "activeCapabilities = "
                            + activeCapabilities + " status = " + status);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_ON_PROJECTION_MODE_ACT_CAP_CHANGE_CAP,
                    activeCapabilities.toString());
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_LAST_ACTIVE_CAPABILITY,
                    lastActiveCapability);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_LAST_ACTIVE_PROJECTION_DEVICE,
                    mProjectionProxy.getLastActiveProjectionDevice());
            DeviceData deviceData = getDeviceDataFromDevId(connectionManagerId);
            if (deviceData != null) {
                String lastActiveCap = mProjectionProxy.getLastActiveProjectionCapability(connectionManagerId);
                // CACDF-104041: Update last active capability in DM before starting other sequences to avoid timing
                // issues
                String activeCapability = DeviceServiceConstants.STRING_EMPTY;
                if (mConnectionManager != null) {
                    activeCapability = mConnectionManager.getActiveProjectionCapability(activeCapabilities);
                }
                mProjectionProxy.updateLastActiveProjectionCapability(connectionManagerId, activeCapability);
                int lastProjectionProfileType = DeviceUtility.getProjectionProfileType(lastActiveCap);
                int profile = DeviceConstants.DEFAULT_PROFILE_TYPE;

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "activeCapabilities "
                        + activeCapabilities);
                Iterator<String> iterator = activeCapabilities.iterator();
                while (iterator.hasNext()) {
                    String capability = iterator.next();
                    switch (capability) {
                        case DeviceServiceConstants.Capability.ANDROID_AUTO:
                        case DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO:
                            profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                            break;

                        case DeviceServiceConstants.Capability.CARPLAY:
                        case DeviceServiceConstants.Capability.WIFI_CARPLAY:
                            profile = DeviceConstants.PROFILE_CAR_PLAY;
                            break;

                        case DeviceServiceConstants.Capability.CARLIFE:
                        case DeviceServiceConstants.Capability.WIFI_CARLIFE:
                            profile = DeviceConstants.PROFILE_CAR_LIFE;
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unknown projection capability");
                            break;
                    }
                }
                int projectionConnectionState = DeviceConstants.ConnectionState.INVALID;
                if (profile != DeviceConstants.DEFAULT_PROFILE_TYPE) {

                    //When carlife projection activates, HMI should close the carlife activity.
                    if (profile == DeviceConstants.PROFILE_CAR_LIFE) {
                        sendCarLifeRequestProjectionStatusToHmi();
                    }

                    if (mConnectionManager != null) {
                        mConnectionManager.addProjectionActiveDevicesFromCms(connectionManagerId);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    }
                    projectionConnectionState = DeviceConstants.ConnectionState.CONNECTED;
                    //CACDF-122422 : check if projection is connected when ecall is active. If yes, stop projection
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ecall status:" + mIsECallIsInProgress);
                    if (mIsECallIsInProgress) {
                        stopActiveProjection();
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Ecall not active");
                        sLogUtility.info(DeviceManagerServiceLogIds.ECALL_NOT_ACTIVE);
                    }
                    int lastConnectionType = getConnectionTypeFromActiveCap(activeCapabilities);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "lastConnectionType = ["
                            + lastConnectionType + "]");
                    if (lastConnectionType != DeviceConstants.INVALID_CONNECTION_TYPE) {
                        deviceData.setLastConnectionType(lastConnectionType);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "lastConnectionType is invalid");
                    }
                    notifyProjectionCapabilitiesChange(deviceData, profile, projectionConnectionState);
                    if (mProjectionProxy.containsWirelessCapability(activeCapabilities)) {

                        //CACDF-70453 : Device not removed from excluded list.
                        addToExcludedList(deviceData.getDeviceId(),
                                DeviceConstants.ConnectionState.CONNECTED);
                        mProjectionProxy.setLastActiveProjectionDevice(connectionManagerId);
                    } else {
                        if (mProjectionProxy.getLastActiveProjectionDevice() != DeviceServiceConstants.INDEX_MINUS_TWO
                                || mProjectionProxy.containsWiredCapability(activeCapabilities)) {
                            mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_ONE);
                        }
                    }
                    //CACPG-9119 - BTSA auto-connection should happen even projection is active.
                    // CACAQ-9253 - Auto-connection not needed for 2.ghz Wifi CP case.
                    if (status == Constants.SUCCESS_STATUS && isAnyProjectionActive()
                            && !isWirelessCpWifeModeSupportedDeviceActive()) {
                        this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                        this.mBluetoothProxy.setAutoConnection(false);
                        startAutoConnection(DeviceConstants.PROFILE_HFP,
                                DeviceConstants.ConnectionState.DISCONNECTED);
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "mLastActiveProjectionDevice = [" + mProjectionProxy.getLastActiveProjectionDevice() + "]");
                } else if (!(activeCapabilities.contains(DeviceServiceConstants.Capability.MTP)
                        || activeCapabilities.contains(DeviceServiceConstants.Capability.IPOD))) {
                    // CACAQ-9835: If AndroidAuto was stopped by tapping on MD side, disable auto-connection
                    // CACAQ-9492: If AndroidAuto was stopped by unplugging, start Wifi AA in next auto-connection
                    mProjectionProxy.handleProjectionDisconnection(deviceData, lastActiveCap);
                    if (mConnectionManager != null) {
                        if (mConnectionManager.isProjectionActiveDeviceFromCms(connectionManagerId)
                                || status == Constants.FAILURE_STATUS) {
                            this.mBluetoothProxy.stopAutoConnectionAfterValidation();
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "start auto connection");
                            startAutoConnection(DeviceConstants.PROFILE_HFP,
                                    DeviceConstants.ConnectionState.DISCONNECTED);
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "not projection"
                                    + " active device from cms");
                        }
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    }

                    projectionConnectionState = DeviceConstants.ConnectionState.DISCONNECTED;
                    // Fix for CACDF-72647
                    // If we have multiple projection capabilities for a device.
                    // Earlier there was a mistake in identifying disconnected projection profile
                    // So we are checking last active active projection and taking profile based on that
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DU_LAST_PROJECTION_PROFILE_TYPE, lastProjectionProfileType);
                    if (lastProjectionProfileType != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                        //reset CP disconnect flag since projection disconnected
                        mIsCpDisconnectionNeeded = false;
                        notifyProjectionCapabilitiesChange(deviceData, lastProjectionProfileType,
                                projectionConnectionState);
                    }
                    if (mConnectionManager != null) {
                        mConnectionManager.removeProjectionActiveDevicesFromCms(
                                connectionManagerId);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                    }
                } else {
                    if (activeCapabilities.contains(DeviceServiceConstants.Capability.MTP)
                            || activeCapabilities.contains(DeviceServiceConstants.Capability.IPOD)) {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                    "ConnectionType set to USB");
                        deviceData.setLastConnectionType(DeviceServiceConstants
                                    .ConnectionType.USB);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                "MTP or IPod Not active");
                    }
                }
                //CACDF-81228 : If device merge occured before updating
                //the Last active Projection capability then update the connectionManagerId
                DeviceData devData = getDeviceData(deviceData.getDeviceId());
                if (devData == null) {
                    devData = mProjectionProxy.checkForDeviceMerge(deviceData);
                    //CACDF-155355 : Avoid NullPointerException
                    if (devData != null) {
                        connectionManagerId = devData.getConnectionManagerDevId();
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_PROJECTION_MODE_ACT_CAP_CHANGE_DEVICE_MERGED,
                                connectionManagerId);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device Merged "
                                + connectionManagerId);
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "Projection mode act cap change devData null");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .CPM_PROJECTION_MODE_ACT_CAP_CHANGE_DEVDATA_NULL);
                    }
                }
                //FRCR-1424:If a projection deactivate notified for a type 2 temp device,
                // delete that device.
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJECTION_CONNECTION_STATE, projectionConnectionState);
                if (projectionConnectionState == DeviceConstants.ConnectionState.DISCONNECTED
                        && DeviceUtility.isType2TempDevice(deviceData)) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_REMOVE_TYPE2_DEVICE);
                    removeDevice(deviceData.getDeviceId());
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_IS_NOT_TEMP);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId or activeCapabilities is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Determine connection type based on active capabilities
     * @param activeCapabilities : active capabilities of device
     * @return connection type of device based on active cap
     */
    private int getConnectionTypeFromActiveCap(Set<String> activeCapabilities) {
        TraceLog.entryLog();
        int lastConnectionType = DeviceServiceConstants.ConnectionType.INVALID;
        if (activeCapabilities != null) {
            if (activeCapabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)
                    || activeCapabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)
                    || activeCapabilities.contains(DeviceServiceConstants.Capability.WIFI_CARLIFE)) {
                lastConnectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;
            } else if (activeCapabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                    || activeCapabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                    || activeCapabilities.contains(DeviceServiceConstants.Capability.CARLIFE)) {
                lastConnectionType = DeviceServiceConstants.ConnectionType.USB;
            } else {
                //Do nothing.
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "activeCapabilities is null");
        }
        TraceLog.exitLog();
        return lastConnectionType;
    }

    /**
     * @brief Method for notify projection capabilities changes
     * @param deviceData : Device information
     * @param profile : Profile type
     * @param projectionConnectionState : Projection connection state.
     */
    private void notifyProjectionCapabilitiesChange(DeviceData deviceData, int profile, int
            projectionConnectionState) {
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            //CACDF-156578: Avoid NullPointerException.
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIFY_PROJECTION_CAP_CHANGE,
                    "CMDevId : " + deviceData.getConnectionManagerDevId() + " Profile :"
                            + profile + " PrjnCnState : " + projectionConnectionState
                            + " ProfileMpStatus : " + profileMap.get(profile));
            if (profileMap.containsKey(profile)) {
                // CACDF-126786: check if there's any change in known projection status
                if (profileMap.get(profile) != projectionConnectionState) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIFY_PROJECTION_STATE_CHANGE);
                    profileMap.put(profile, projectionConnectionState);
                    deviceData.setProfileMap(profileMap);
                    // CACAQ-19008 : Remove connecting... text after getting projection status.
                    if (profile == DeviceConstants.PROFILE_ANDROID_AUTO
                            || profile == DeviceConstants.PROFILE_CAR_PLAY) {
                        deviceData.setProfileConnectingTextShowStaus(profile, false);
                    }
                    //FRCR-1424:If wired CP active capability change received for a new device
                    // during max device case add that device as type 2 temporary device
                    if (deviceData.getCpProjectionRequestCalledMaxDevice()) {
                        deviceData.setCpProjectionRequestCalledMaxDevice(false);
                        String leastUsedDevice = getLeastUsedDevice();
                        //CACDF-147956,FRCR-1424:Check max device condition before adding the
                        // device as type 2 device
                        List<String> sortedDeviceList = getSortedDeviceList();
                        if (leastUsedDevice != null && sortedDeviceList != null
                                && sortedDeviceList.size() > getMaxDeviceCount()) {
                            sLogUtility.info(DeviceManagerServiceLogIds.CPM_TYPE2_DEVICE_ADDED);
                            deviceData.setDeviceType(DeviceConstants.DEVICE_TEMP);
                        } else {
                            sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOT_MAX_CASE);
                        }
                        mDeviceListManager.addDevice(deviceData);
                    } else {
                        sLogUtility.info(DeviceManagerServiceLogIds.CPM_WIRED_CARPLAY_PROJECTION_MAX_DEVICE_FALSE);
                    }
                    sPairedDeviceListMap.put(deviceId, deviceData);
                    notifyDeviceDataWhenChanged(deviceData);
                    mEventProducer.notifyProfileStatusChanged(deviceId, profile, projectionConnectionState);
                    mEventProducer.notifyOnProjectionProfileStatusChanged(deviceData, projectionConnectionState);
                    onProjectionProfileStatusChanged(deviceData.getDeviceId(), profile, projectionConnectionState);
                    mEventProducer.broadCastDndProjectionStatusToHmi(mProjectionProxy.isAnyProjectionActive(),
                            mGlobalDndStatus);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID + deviceId + "profile :"
                            + profile + "projectionConnectionState :" + projectionConnectionState);
                } else {
                    // CACDF-126786: If projection state is not changed, do not send notifications
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIFY_PROJECTION_STATE_NOT_CHANGE);
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROFILE_MAP_NO_PROFILE_KEY);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null ");
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_DATA_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update Bluetooth Address of {@link DeviceData}
     * @param connectionManagerId : Connection manager id
     * @param btAddress : Bluetooth Address
     */
    @Override
    public void updateBluetoothAddress(int connectionManagerId, String btAddress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONNECTION_MANAGER_ID + connectionManagerId
                + "], btAddress = [" + btAddress + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS, connectionManagerId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_ID, btAddress);
        DeviceData deviceData = getDeviceDataFromDevId(connectionManagerId);
        if (mDeviceListManager != null
                && deviceData != null
                && deviceData.getDeviceId() != null
                && btAddress != null
                && !btAddress.isEmpty()) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_UPDATE_BT_ADDRESS_DEVICE_DATA, deviceData.toString());
            // Merge between known devices
            String deviceIdToRemove = deviceData.getDeviceId();
            if (!btAddress.equals(deviceIdToRemove)) {
                this.mBluetoothProxy.updateConnectionProgress(deviceIdToRemove, btAddress);
                TraceLog.log(DeviceServiceConstants.TAG, "sPairedDeviceListMap before updating = "
                        + sPairedDeviceListMap);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_MAP_BEFORE_UPDATING,
                        "" + sPairedDeviceListMap);
                // update device id and bluetooth address
                deviceData.setDeviceId(btAddress);
                deviceData.setBluetoothAddress(btAddress);
                DeviceData deviceDataToRemove = getDeviceData(btAddress);
                if (deviceDataToRemove != null) {
                    deviceDataToRemove = getDeviceData(btAddress);
                    boolean removedDeviceDndStatus = deviceDataToRemove.getDndStatus();
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "removedDeviceDndStatus:"
                            + removedDeviceDndStatus);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_REMOVE_DND_STATUS,
                            removedDeviceDndStatus);
                    // CACDF-29615 - Setting DND status of BT connected device to wired device data
                    if (removedDeviceDndStatus) {
                        deviceData.setDndStatus(true);

                    }
                    List<Integer> bothSupportingProfiles = DeviceUtility.getBothSupportingProfiles(
                            deviceData, deviceDataToRemove);
                    if (bothSupportingProfiles != null) {
                        deviceData.setSupportingProfiles(bothSupportingProfiles);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                "bothSupportingProfiles is null");
                    }
                    HashMap<Integer, Integer> profileMap = deviceDataToRemove.getProfileMap();
                    if (profileMap != null) {
                        deviceData.setProfileMap(profileMap);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceDataToRemove.getProfileMap is null");
                    }
                    // CACDF-73731: Keep profile enable status of BT device in final deviceData
                    HashMap<Integer, Boolean> profileEnableStatus = deviceDataToRemove.getProfileEnableStatus();
                    if (profileEnableStatus != null) {
                        deviceData.setProfileEnableStatusMap(profileEnableStatus);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "profileEnableStatus is null");
                    }
                    //CACAQ-7407: projection connection status for deviceData should be set according
                    // to changed device list with merge_to connection manager id.
                    DeviceInformation deviceInformation = mConnectionManager
                            .getDeviceInfo(connectionManagerId);
                    mProjectionProxy.updateProjectionConnectionStatusFromDeviceInfo(deviceData,
                            deviceInformation);
                } else {
                    deviceDataToRemove = new DeviceData();
                    deviceDataToRemove.setDeviceId(deviceData.getUsbSerialNumber());
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceDataToRemove = " + deviceDataToRemove);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE + btAddress + " not found");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_NOT_FOUND, btAddress);
                }

                int lastConnectionType = getLastConnectionType(deviceData.getConnectionManagerDevId());
                if (lastConnectionType != DeviceServiceConstants.ConnectionType.INVALID) {
                    deviceData.setLastConnectionType(lastConnectionType);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "invalid connection type");
                }

                mDeviceListManager.addDevice(deviceData);
                mProjectionProxy.setProjectionActiveState(deviceData);

                mDeviceListManager.setSupportedProfiles(btAddress, deviceData.getSupportingProfiles());
                sPairedDeviceListMap.put(btAddress, deviceData);
                // delete previous device
                sPairedDeviceListMap.remove(deviceIdToRemove);
                mDeviceListManager.removeDevice(deviceIdToRemove);
                // notify device status change
                //CACDF-132786:Fix for the delay in updating merge status to HMI
                mEventProducer.notifyPairedDeviceListChanged();
                //CACDF-81228 : Need to update projection profile status after device merge
                validateConnectionStatus(connectionManagerId, deviceData);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device = " + deviceIdToRemove
                        + " removed and device = " + btAddress + " added");
                sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_REMOVED,
                        deviceDataToRemove.toString());
                sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_ADDED,
                        deviceData.toString());
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE,
                        "device = " + deviceIdToRemove + " removed and device = "
                                + btAddress + " added");
                TraceLog.log(DeviceServiceConstants.TAG, "sPairedDeviceListMap after updating = "
                        + sPairedDeviceListMap);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_MAP_AFTER_UPDATING,
                        "" + sPairedDeviceListMap);
                mEventProducer.notifyProjectionDeviceChanged(deviceData, deviceDataToRemove);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "same device = " + btAddress);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_SAME_DEVICE, btAddress);
            }
        } else if (mDeviceListManager != null && deviceData == null && btAddress != null
                && getDeviceData(btAddress) != null) {
            // Merge between known and unknown device. Update connectionManagerId.
            deviceData = getDeviceData(btAddress);
            deviceData.setConnectionManagerDevId(connectionManagerId);
            sPairedDeviceListMap.put(btAddress, deviceData);
            mDeviceListManager.setConnectionManagerDevId(btAddress, connectionManagerId);
            mEventProducer.notifyPairedDeviceListChanged();
            //CACDF-76328:Need to update update projection profile status after device merge
            validateConnectionStatus(connectionManagerId, deviceData);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_UPDATED_CM_ID);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mDeviceListManager, deviceData, deviceData.getId,"
                    + " btAddress is null or btAddress is empty");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_LIST_MGR_IS_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to compare connection status
     * @param connectionManagerId : Connection manager id
     * @param deviceData : DeviceData instance.
     */
    private void validateConnectionStatus(int connectionManagerId, DeviceData deviceData) {
        TraceLog.entryLog();
        if (mConnectionManager != null) {
            String activeCapability = mConnectionManager.getActiveCapability(connectionManagerId);
            int projectionProfile = DeviceUtility.getProjectionProfileType(activeCapability);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PROJECTION_PROFILE,
                    "activeCapability " + activeCapability + "projectionProfile  " + projectionProfile);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "validateConnectionStatus "
                    + "activeCapability " + activeCapability + "projectionProfile  " + projectionProfile);
            int connectionStatus = mProjectionProxy.getProjectionProfileConnectionStatus(deviceData);
            if (projectionProfile != DeviceConstants.DEFAULT_PROFILE_TYPE) {
                //CACDF-81228 : If device merge occured when projection connected
                //update the Last active projection capability of merged device
                mProjectionProxy.updateLastActiveProjectionCapability(connectionManagerId, activeCapability);
            }
            //If projection status of merge device is not connected
            //and that have projection active capability then need to update the status of merged device
            // CACDF-145773 : If device merge occurred, notify connected status to media and HMI.
            if (connectionStatus != DeviceConstants.ConnectionState.INVALID) {
                mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(connectionManagerId,
                        connectionStatus, DeviceServiceConstants.ProjectionType.WIRELESS);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_CONNECTION_MANAGER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Get last connection type of device based on active capabilities
     * @param connectionManagerDevId : Id of device
     * @return connection type of device
     */
    private int getLastConnectionType(int connectionManagerDevId) {
        TraceLog.entryLog();
        int lastConnectionType = DeviceServiceConstants.ConnectionType.INVALID;
        if (mConnectionManager != null) {
            DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(connectionManagerDevId);
            if (deviceInfo != null) {
                Set<String> activeCapabilities = deviceInfo.getActiveCapabilities();
                lastConnectionType = getConnectionTypeFromActiveCap(activeCapabilities);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "lastConnectionType = [" + lastConnectionType + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_LAST_CONNECTION_TYPE,
                new Integer[]{connectionManagerDevId, lastConnectionType});
        TraceLog.exitLog();
        return lastConnectionType;
    }

    /**
     * @brief Method to update device name of device
     * @param deviceInfo : Instance of {@link DeviceInformation}
     */
    @Override
    public void updateDeviceName(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceInfo = [" + deviceInfo + "]");
        if (deviceInfo != null) {
            String deviceName = deviceInfo.getName();
            if (deviceName != null && !deviceName.isEmpty()) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceName = [" + deviceName + "]");
                DeviceData deviceData = getDeviceDataFromDevId(deviceInfo.getId());
                sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_UPDATE_DEVICE_NAME, deviceName);
                sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_UPDATE_DEVICE_NAME_DEVICE,
                        deviceInfo.getId());
                if (deviceData != null) {
                    deviceData.setDeviceName(deviceName);
                    sPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
                    mDeviceListManager.updateDeviceName(deviceData);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device name updated");
                    notifyDeviceDataWhenChanged(deviceData);
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceName is null or empty");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Remove device from DB
     * @param connectionManagerId : Device ID of device
     */
    @Override
    public void removeDeviceFromDb(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_CONNECTION_MANAGER_ID + connectionManagerId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_REMOVE_DEVICE_FROM_DB,
                connectionManagerId);
        DeviceData deviceData = getDeviceDataFromDevId(connectionManagerId);
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            mDeviceListManager.removeDevice(deviceId);
            this.mBluetoothProxy.removeDevicesFromMap(deviceId, connectionManagerId);
            removeDeviceFromDeviceListMap(deviceId);
            //Device is deleted, Removing the device data from excluded list
            addToExcludedList(deviceId, DeviceConstants.ConnectionState.CONNECTED);
            //Device is deleted, Removing the deleted device from reconnection list
            mReconnectionList.remove(deviceId);
            mEventProducer.notifyPairedDeviceListChanged();
            mEventProducer.notifyDeviceDeletion(deviceId, false, deviceData);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "device not found in db");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if any projection active for menubar icon change.
     * @return boolean : Status of projection
     */
    public boolean isAnyProjectionActiveForMenuBarIconStatus() throws RemoteException {
        boolean isProjectionActive = false;
        if (mConnectionManager != null) {
            isProjectionActive = mConnectionManager.getActiveProjectionListForMenubarIconStatus();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isAnyProjectionActive - "
                    + isProjectionActive);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CPM_IS_ANY_PROJECTION_ACTIVE, isProjectionActive);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
        return isProjectionActive;
    }

    /**
     * @brief Invoked when switch projection popup is clicked
     * @param deviceId    : DeviceId of device
     * @param profileType : Profile type of device
     * @param clickType   : Yes, No, Close(X), Other(Outside touch)
     */
    public void onSwitchProjectionPopupClick(int deviceId, int profileType, int clickType) {
        mProjectionProxy.onSwitchProjectionPopupClick(deviceId, profileType, clickType);
    }


    /**
     * @brief This method will trigger when ever user profile changes.
     * @param changedStatus : changed account status
     */
    @Override
    public void notifyPersonalAccountChanged(int changedStatus) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIF_PERS_ACC_CHANGED_STATUS, changedStatus);
        if (changedStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL) {
            deleteAllDevices();
        } else if (changedStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET) {
            if (mDeviceManagerAsyncCallImpl != null) {
                mDeviceManagerAsyncCallImpl.setMultiPhoneSupport(true);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "notifyPersonalAccountChange :"
                        + CPM_DMACI_NULL);
            }

        } else {
            getPersonalAccountDeviceData();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to delete all the paired devices
     */
    private void deleteAllDevices() {
        TraceLog.entryLog();
        // Fetch all the deviceIds in device list.
        mPendingDeletionList.clear();
        mPendingDeletionList = new ArrayList<>(sPairedDeviceListMap.keySet());
        mCurrentDeletedDevice = null;
        processPendingDeletion();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to process the pending device deletion list.
     */
    private void processPendingDeletion() {
        TraceLog.entryLog();
        // Delete the first item in pending list
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEL_PENDG_ITEMS, mPendingDeletionList.toString());
        if (mCurrentDeletedDevice == null && !mPendingDeletionList.isEmpty()) {
            mCurrentDeletedDevice = mPendingDeletionList.get(DeviceServiceConstants.ARRAY_INDEX_ZERO);
            mPendingDeletionList.remove(mCurrentDeletedDevice);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_RMV_FIRST_ITEM, mCurrentDeletedDevice);
            unPairDevice(mCurrentDeletedDevice);
        }

        // if BOND_NONE is not notified from BT stack, start timer to clear current device and
        // process the pending list.

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check connected device is added in Device DB or not.
     * @param deviceInformation : Instance of deviceInformation.
     * @param deviceAddress : Device MAC address.
     * @param connectionType : Device connection type.
     * @param  cpProjectionRequestCalled : true if CP projection request called during max device case
     */
    @Override
    public void checkAndAddProjectionDeviceToDb(DeviceInformation deviceInformation, String
            deviceAddress, int connectionType, boolean cpProjectionRequestCalled) {
        TraceLog.entryLog();
        if (deviceInformation != null && deviceAddress != null && !deviceAddress.isEmpty()) {
            //CACDF-66737 : USB not responding after device switch and device list shown as empty
            if (sPairedDeviceListMap != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "checkAndAddProjectionDeviceToDb sPairedDeviceListMap :: "
                                + sPairedDeviceListMap.toString());
            }

            if (connectionType == DeviceServiceConstants.ConnectionType.USB) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "deviceInformation : " + deviceInformation + CPM_DIV_ADDRESS
                                + deviceAddress + CPM_CONN_TYPE + connectionType);

                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_DEVICE_INFO,
                        deviceInformation.toString());
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_DEVICE_ADDRESS,
                        deviceAddress);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_CONN_TYPE,
                        connectionType);


                addUsbDeviceToDb(deviceInformation, deviceAddress, cpProjectionRequestCalled);
                DeviceData deviceData = getDeviceData(deviceAddress);
                updateProjectionCapabilities(deviceData, deviceInformation.getCapabilities(),
                        connectionType);
                Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();

                // Check and update projection active capabilities.
                if (activeCapabilities != null && !activeCapabilities.isEmpty()) {
                    onProjectionModeActiveCapabilitiesChanged(deviceInformation.getId(),
                            activeCapabilities, Constants.SUCCESS_STATUS,
                            deviceInformation.getLastActiveCapability(),
                            DeviceServiceConstants.ProjectionType.WIRELESS);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "activeCapabilities is "
                            + activeCapabilities);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_ACTIVE_CP_NULL_OR_EMPTY);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        CPM_DIV_ADDRESS + deviceAddress
                                + CPM_CONN_TYPE + connectionType);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_ACTIVE_CAPABILITIES_NULL_OR_EMPTY);
            }

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceInformation and deviceAddress is null " + CPM_CONN_TYPE + connectionType);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_DEVICE_INFO_OR_DEVICE_ADDRESS_NULL);
        }
    }

    /**
     * @brief Method used to check whether the E call is in progress
     * @return boolean : returns true if E call is active.
     */
    @Override
    public boolean getIsECallInProgress() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getIsECallInProgress +++ -> "
                + mIsECallIsInProgress);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_TBM_CALL_STATUS_CHANGED,
                mIsECallIsInProgress);
        return mIsECallIsInProgress;
    }

    /**
     * @brief Method used to check whether the E call is in progress
     * @param status : true when E call is on going
     */
    public void setECallIsInProgress(boolean status) {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_SET_TBM_CALL_STATUS_CHANGED, status);
        mIsECallIsInProgress = status;
    }

    /**
     * @brief Clear Last Projection Active device
     */
    @Override
    public void clearLastActiveProjectionDevice() {
        mProjectionProxy.setLastActiveProjectionDevice(DeviceServiceConstants.INDEX_MINUS_TWO);
    }

    /**
     *  @brief Method to perform change the profile enable/disable status on the basis of deviceId
     *  @param deviceId : Device address from DeviceData
     *  @param profileType : Profile type of Device
     *  @param enableStatus : profile enabled or not
     *  @param isFromSettings : true is it is called from settings screen
     */
    @Override
    public void changeProfileEnableStatus(String deviceId, int profileType, boolean enableStatus,
                                          boolean isFromSettings) {
        if (mDeviceManagerAsyncCallImpl != null) {
            mDeviceManagerAsyncCallImpl.changeProfileEnableStatus(deviceId, profileType,
                    enableStatus, isFromSettings);
        } else {
            // do nothing
        }
    }

    /**
     * @brief Method used to get market area
     * @return  int : return the current market area
     */
    @Override
    public int getMarketType() {
        return mPhoneServiceInterface.getMarketType();
    }

    /**
     * @brief Method used to handle E call status changes
     * @param callType : represents the call_type
     * @param callStatus : represents the call_state
     */
    public void handleTbmCallStatusChanged(int callType, int callStatus) {
        this.mBluetoothProxy.handleTbmCallStatusChanged(callType, callStatus);
    }

    /**
     * @brief Method to get the TBM E call status
     * @return Integer : Returns ECall started or terminated status.
     */
    public int getECallStatus() {
        int eCallStatus = DeviceConstants.EPhoneCallType.NO_CALL;
        if (mBluetoothProxy != null) {
            eCallStatus = mBluetoothProxy.getECallStatus();
        }
        return eCallStatus;
    }

    /**
     * @brief Notifies call end status
     */
    public void notifyCallEnded() {
        TraceLog.entryLog();
        if (mConnectionManager != null) {
            mConnectionManager.notifyCallEnded();
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove First Item From InformationList and run requestProjection first device
     * @param mDeviceId : Connection manager dev id
     */
    private void removeFirstItemFromInformationList(int mDeviceId) {
        if (!mDeviceInformationList.isEmpty()
                && mDeviceInformationList.get(DeviceServiceConstants.ARRAY_FIRST_INDEX).getId()
                == mDeviceId) {
            mDeviceInformationList.remove(DeviceServiceConstants.ARRAY_FIRST_INDEX);
        }
        requestProjectionFirstDevice();
    }

    /**
     * @brief This method will add the device to device table
     * @param deviceData : DeviceData instance.
     */
    private void addDevice(DeviceData deviceData) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "add Device" + deviceData);
        // Fix for CACDF-29330 : Get the least used device before new device adding to the database.
        // Because, after adding to the database, the newly paired device placed top of the list
        // So second last positioned device got deleted
        String leastUsedDevice = getLeastUsedDevice();
        mDeviceListManager.addDevice(deviceData);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_CP_PROJECTION_REQUESTED,
                deviceData.getCpProjectionRequestCalledMaxDevice());
        if (mConnectionManager != null) {
            //FRCR-1424:Remove least used device only if CP projection is not requested during max device case
            //CACDF-147960,FRCR-1424:Avoid removing least used Device if device added to DB is iPod
            DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(deviceData.getConnectionManagerDevId());
            /*Here condition is added to check whether connected device has only
            iPod Capabilites or if the device is connected in REAR/UNKNOWN port.
            If iPod device,exclude from removeLeastUsedDevice()
            */
            if (!(mProjectionProxy.isIpodDeviceInfo(deviceInfo)
                    || mConnectionManager.isIpodProjectionRequired(deviceInfo))
                    && leastUsedDevice != null
                    && !leastUsedDevice.isEmpty()
                    && !deviceData.getCpProjectionRequestCalledMaxDevice()) {
                removeLeastUsedDevice(leastUsedDevice);
            } else {
                // Max device count not reached
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_ADD_DEVICE_CONNECTION_MANAGER_NULL);
        }
    }

    /**
     * @brief Method to check any user requested projection is pending
     *         during projection auto connection.
     */
    public void checkPendingUserProjectionRequests() {
        mProjectionProxy.checkPendingUserProjectionRequests();
    }

    /**
     * @brief Method to reset Diag Disconnection counter value
     */
    public void resetDisconnectionCount() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Disconnection counter set to zero");
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_RESET_DISCONNECTION_COUNT,
                "mDisconnectionCount: " + mDisconnectionCount);
        mDisconnectionCount = DeviceConstants.DEFAULT_INITIALIZE_VALUE;
        TraceLog.exitLog();
    }

    /**
     * @brief Methos used to clear connection progress for a device.
     * @param connectionManagerDeviceId : Conn. Manager id.
     */
    public void clearConnectionProgressForDevice(int connectionManagerDeviceId) {
        TraceLog.entryLog();
        String deviceId = null;
        // Fix for CACDF-97929
        // Pass corresponding device id, if available
        DeviceData deviceData = getDeviceDataFromDevId(connectionManagerDeviceId);
        if (deviceData !=  null) {
            deviceId = deviceData.getDeviceId();
        }
        this.mBluetoothProxy.clearConnectionProgressValue(deviceId, connectionManagerDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle projection request  callback
     * @param connectionManagerDeviceId : deviceId
     * @param profile : profile
     */
    public void handleProjectionRequestCallback(int connectionManagerDeviceId, int status, int profile) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_HANDLE_REQUEST_PROJECTION_CALLBACK_STATUS,
                new Integer[]{connectionManagerDeviceId, status, profile});
        TraceLog.log(DeviceServiceConstants.TAG,
                "connectionManagerDeviceId : " + connectionManagerDeviceId
                        + " status: " + status
                        + " profile: " + profile);
        clearConnectionProgressForDevice(connectionManagerDeviceId);
        DeviceData deviceData = getDeviceDataFromDevId(connectionManagerDeviceId);
        TraceLog.log(DeviceServiceConstants.TAG, CPM_DEV_DATA + deviceData);
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            if (status != Constants.SUCCESS_STATUS) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "FAILURE_STATUS");
                processPendingItems(profile, DeviceConstants.ConnectionState.DISCONNECTED, deviceId);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "SUCCESS_STATUS");
                // CACDF-161731: Notify projection disconnection status to PhoneHMI,
                // if projection is success, connecting text is showing & active capability is empty.
                if (mConnectionManager != null) {
                    DeviceInformation deviceInformation = mConnectionManager
                            .getDeviceInfo(connectionManagerDeviceId);
                    if (deviceInformation != null) {
                        Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();
                        //CACDF-162856:Phone drop down arrow icon doesn't displayed
                        //Notify projection disconnection status to phone HMI when projection is
                        //success and in connecting state.
                        String activeProjection = "";
                        if (activeCapabilities != null && !activeCapabilities.isEmpty()) {
                            activeProjection = mConnectionManager.getActiveProjectionCapability(activeCapabilities);
                            sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_CAP,
                                    activeCapabilities.toString());
                        }
                        if (activeProjection != null && !activeProjection.isEmpty()) {
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_PROJECTION_CAP,
                                    activeProjection);
                        } else {
                            if (deviceData.getProfileMap().get(profile)
                                    == DeviceConstants.ConnectionState.CONNECTING) {
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_CAP_NULL);
                                notifyProjectionCapabilitiesChange(deviceData, profile,
                                        DeviceConstants.ConnectionState.DISCONNECTED);
                            }
                        }
                    }
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_CM_NULL);
                }
                // Handle profile requests if already in queue.
                mBtProfileQueueHandler.handleProfileRequestsInQueue(deviceId, profile);
                TraceLog.log(DeviceServiceConstants.TAG, "removeDevicesFromMap");
                this.mBluetoothProxy.removeDevicesFromMap(deviceId, connectionManagerDeviceId);
                this.mBluetoothProxy.stopAutoConnection();
                //CACDF-141668 : If start Ecall while projection is in the process
                // of connecting,we request to disconnect all connected devices
                // when projection profile gets connected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HPRC_ecall status:" + mIsECallIsInProgress);
                sLogUtility.info(DeviceManagerServiceLogIds.HPRC_ECALL_STATUS, mIsECallIsInProgress);
                if (mIsECallIsInProgress) {
                    mBluetoothProxy.disconnectAllConnectedDevices();
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "HPRC_Ecall not active");
                    sLogUtility.info(DeviceManagerServiceLogIds.HPRC_ECALL_NOT_ACTIVE);
                }
                TraceLog.exitLog();
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
        }
    }

    /**
     * Method to check whether the request is for stop projection
     */
    public boolean isStopProjectionRequest(int action) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_STOP_PROJECTION_REQUEST_ACTION, "action: " + action);
        boolean isStop = false;
        if (action == DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE
                || action == DeviceServiceConstants.RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE
                || action == DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE
                || action == DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE
                || action == DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE) {
            isStop = true;
        }
        TraceLog.exitLog();
        return isStop;
    }

    /**
     * @brief This method will set the supported profiles for a device
     * @param deviceId : Device Id of the device
     * @param supportedProfiles : List&lt;Integer&gt; - Supported profiles as a list
     */
    public void setSupportedProfilesToDlm(String deviceId, List<Integer> supportedProfiles) {
        mDeviceListManager.setSupportedProfiles(deviceId, supportedProfiles);
    }

    /**
     * @brief This method will check the projection is enabled or not
     * @param deviceData : Instance of {@link DeviceData}
     * @return true if projection is enabled
     */
    public boolean isProjectionEnabled(DeviceData deviceData) {
        return mProjectionProxy.isProjectionEnabled(deviceData);
    }

    /**
     * @brief Update Projection capabilities of device
     * @param deviceData : Instance of {@link DeviceData}
     */
    public void updateProjectionCapabilitiesToDlm(DeviceData deviceData) {
        mDeviceListManager.updateProjectionCapabilities(deviceData);
    }

    /**
     * @brief This method will enable /disable the phone
     * @param deviceId : Device Id of the device
     * @param profileEnableStatus : Map of profile enable status
     */
    public void setProfileEnableStatusToDlm(String deviceId,
                                       HashMap<Integer, Boolean> profileEnableStatus) {
        mDeviceListManager.setProfileEnableStatus(deviceId, profileEnableStatus);
    }

    /**
     * @brief Disconnects HFP of the specified device
     * @param deviceId : BT address of the device
     */
    public void timerDisconnectHfp(String deviceId) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  CPM_DEV_ID_VAL + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_TIMER_DISCONNECT_HFP, deviceId);
        if (deviceId != null) {
            this.mBluetoothProxy.addDisconnectHfpToQueue(deviceId);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CPM_DEV_ID_IS_NULL);
        }
    }

    /**
     * @brief Method used to onApp events.
     * @param ignitionStatus : Status of ignition.
     */
    public void handleOnAppEvents(boolean ignitionStatus) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRVC_CPM_ON_APP_STATUS, ignitionStatus);
        if (ignitionStatus) {
            // Regarding CACDF-17378
            checkUsbConnectionStatusProjection();
        } else {
            try {
                //CACDF-120670 : reset lastmode trigger status to execute lastmode in next ignition
                LastModeTimer.getInstance().resetLastModeStatusVariables();
                cancelAutoConnectionTimer();
                mBtProfileQueueHandler.cancelTimer();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManager ignition off");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_MANAGER_ON_APP_STATUS_FALSE);
            } catch (Exception e) {
                TraceLog.exceptionLog("Exception in handleOnAppEvents ", e);
                sLogUtility.error(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_ON_APP_EXCPETION, e.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get device list from HU.
     */
    @Override
    public void getBondedDeviceListFromHu() {
        if (getBtOnStatus()) {
            initialisePairedDeviceList();
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANGER_BT_STATUS_OFF);
        }
    }

    /**
     * @brief : This method will called when a bluetooth device is found
     */
    public boolean checkFullStateTimerExpired() {
        TraceLog.entryLog();
        boolean isTimerExpired = LastModeTimer.getInstance().isLastModeTimerExpired();
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANGER_IS_TIMER_EXPIRED, isTimerExpired);
        TraceLog.exitLog();
        return isTimerExpired;
    }

    /**
     * @brief : This to clear pending wired device info list while IGN off
     */
    public void clearPendingWiredDeviceInfoList() {
        TraceLog.entryLog();
        if (mConnectionManager != null) {
            mConnectionManager.clearPendingWiredDeviceInfoList();
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANGER_PENDING_WIRED_INFO_CLEARED);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "mConnectionManager or mPendingWiredDeviceInfoList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when an active wired projection device detached.
     * @param profile : Last active profile.
     * @param deviceId : DeviceId for the same.
     */
    public void notifyProjectionProfileDisconnected(int profile, int deviceId) {
        TraceLog.entryLog();
        DeviceData data = sPairedDeviceListMap.getDeviceDataFromConnMgrDevId(deviceId);
        mEventProducer.notifyProjectionProfileDisconnected(profile, data);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call cancel projection request
     * @param profile : Device Profile.
     * @param deviceId : Device Id
     */
    public void cancelProjectionRequest(String profile, String deviceId) {
        TraceLog.entryLog();
        if (mConnectionManager != null) {
            mConnectionManager.cancelProjectionRequest(profile, deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if projection scren showing or not
     * @return boolean : status
     */
    public boolean isProjectionScreenShowing() {
        return mProjectionProxy.isProjectionScreenShowing();
    }

    /**
     * @brief Method used to create explicit intent for DMM
     * @return Intent
     */
    public Intent createExplicitIntentForDmm() {
        return mProjectionProxy.createExplicitIntentForDmm();
    }

    /**
     * @brief Method used to cancel BT timer
     * @param deviceData : device data
     * @param profileType : profile
     */
    public void cancelTimer(DeviceData deviceData, int profileType) {
        this.mBluetoothProxy.cancelTimer(deviceData, profileType);
    }

    /**
     * @brief  Method used to check if any projection request processing in queque
     * @return boolean : status
     */
    public boolean isAnyProjectionRequestProcessingInQueue() {
        return mBtProfileQueueHandler.isAnyProjectionRequestProcessingInQueue();
    }

    /**
     *
     * @brief Method used to handle when profile status changes
     * @param profile : profile
     * @param status : connection status
     * @param device : device
     * @param disconnectionStatus : disconnection status
     */
    public void onPhoneProfileStatusChanged(int profile, int status, BluetoothDevice device,
                                            boolean disconnectionStatus) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.ON_PHONE_PROFILE_STATUS,
                new Integer[]{status, profile});
        sLogUtility.info(DeviceManagerServiceLogIds.ON_PHONE_PROFILE_DIS_STATUS, disconnectionStatus);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_VAL_STAT + status
                + CPM_VAL_PROFILE + profile + "]");
        DeviceData deviceData = getDeviceData(device.getAddress());
        if (deviceData != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.PHONE_STATUS_CHANGE_DIV_ID,
                    deviceData.getDeviceId());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId = " + deviceData.getDeviceId());
            boolean enableStatus = deviceData.getProfileEnableStatus().get(DeviceConstants
                    .PROFILE_HFP);
            boolean chargeOnlyMode = deviceData.getChargeOnlyMode();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_ENABLE_STATUS
                    + enableStatus
                    + " chargeOnlyMode : " + chargeOnlyMode + " PbapPermission : "
                    + deviceData.isPbapPermissionRequested());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_DEVICE_START_ON_PROFILE_STATUS_CHANGED_ENABLE_STATUS,
                    enableStatus, CPM_ENABLE_STATUS + enableStatus);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_START_ON_PROFILE_STATUS_CHANGED_CHARGE_ONLY,
                    chargeOnlyMode, "chargeOnlyMode : " + chargeOnlyMode);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DEVICE_START_ON_PROFILE_STATUS_CHANGED_DISCONNECTION_STATUS,
                    disconnectionStatus);
            boolean isAppleDeviceOrNot = deviceData.isAppleorNot();
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_START_ON_PROFILE_STATUS_CHANGED_IS_APPLE,
                    " isAPPle : " + isAppleDeviceOrNot
                            + " PbapPermission : " + deviceData.isPbapPermissionRequested());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isAppleDeviceOrNot : " + isAppleDeviceOrNot);
            if (isAppleDeviceOrNot) {
                //CACAQ-8981  handling siri eyes free At commands when Hfp recieved before bonded
                initializeSiriEyesFreeMode(profile, status, device);
            }
            //Condition added as part of fix CACDF-88852.
            if (!deviceData.isPbapPermissionRequested()) {
                initiatePbapAccessPermission(deviceData, profile, status, device);
            }
            if (isValidHfpConnection(deviceData, enableStatus)) {
                if (!chargeOnlyMode && !disconnectionStatus) {
                    updateMapAndHandleStateChange(profile, status, device, deviceData);
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds.ON_PHONE_PROFILE_STATUS_DIS_STATUS);
                    if (status == DeviceConstants.ConnectionState.CONNECTED) {
                        updateMapAndHandleAssociatedProfileDisconnection(profile, status, device,
                                deviceData);
                    } else {
                        sLogUtility.info(DeviceManagerServiceLogIds.PHONE_PROFILE_STATUS_NOT_CONNECTED);
                        notifyAndHandleAssociatedProfileDisconnection(profile, status, device);
                    }
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.ON_PHONE_PROFILE_STATUS_HFP_CONN_INVALID);
                // CACDF-131780 : Do not disconnect HFP when AA projection request ongoing.
                if (status == DeviceConstants.ConnectionState.CONNECTED && !isAnyProjectionActive()
                        && mConnectionManager != null
                        && !mConnectionManager.isAaProjectionRequestOngoing(deviceData.getConnectionManagerDevId())) {
                    // CACDF-44505 - EMEA market use case when HFP enable status is false
                    // after active android auto.
                    if (!(profile == DeviceConstants.PROFILE_PBAP && mBluetoothProxy
                            .isDeviceProfileConnected(deviceData.getDeviceId(), DeviceConstants.PROFILE_HFP))) {
                        updateMapAndHandleAssociatedProfileDisconnection(profile, status, device,
                                deviceData);
                    } else {
                        sLogUtility.info(DeviceManagerServiceLogIds.DMS_CPM_PHONE_PROFILE_STATUS_CHANGE_HFP_CONNECTED,
                                "HFP is connected. So not required to disconnect Pbap");
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "HFP is connected. So not required to disconnect Pbap");

                    }

                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds.PHONE_PROFILE_STATUS_DISCONNECTED);
                    notifyAndHandleAssociatedProfileDisconnection(profile, status, device);
                }
            }
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.PHONE_STATUS_CHANGED_DEVICE_DATA_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Device Data null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle when BTSA connection status changed
     * @param profile : profile
     * @param status : connection status
     * @param device : device
     * @param disconnectionStatus : disconnection status
     */
    public void onBtsaProfileStatusChanged(int profile, int status, BluetoothDevice device,
                                           boolean disconnectionStatus) {
        TraceLog.entryLog();
        DeviceData deviceData = getDeviceData(device.getAddress());
        if (deviceData != null) {
            boolean enableStatus = deviceData.getProfileEnableStatus().get(DeviceConstants
                    .PROFILE_A2DP);
            boolean chargeOnlyMode = deviceData.getChargeOnlyMode();

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_ENABLE_STATUS + enableStatus
                    + " chargeOnlyMode : " + chargeOnlyMode);

            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_ON_BTSA_STATUS_CHANGED_ENABLE_STATUS, enableStatus,
                    CPM_ENABLE_STATUS + enableStatus);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_ON_BTSA_STATUS_CHANGED_CHARGE_ONLY, chargeOnlyMode,
                    "chargeOnlyMode : " + chargeOnlyMode);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_START_ON_BTSA_STATUS_CHANGED_DISCONN_STATUS,
                    disconnectionStatus);

            if (enableStatus || isValidAndEnabledConnection(deviceData, enableStatus)) {
                if (!chargeOnlyMode && !disconnectionStatus) {
                    updateMapAndHandleStateChange(profile, status, device, deviceData);
                } else {
                    if (status == DeviceConstants.ConnectionState.CONNECTED) {
                        updateMapAndHandleAssociatedProfileDisconnection(profile, status, device,
                                deviceData);
                    } else {
                        notifyAndHandleAssociatedProfileDisconnection(profile, status, device);
                    }
                }
            } else {
                if (status == DeviceConstants.ConnectionState.CONNECTED) {
                    updateMapAndHandleAssociatedProfileDisconnection(profile, status, device, deviceData);
                } else {
                    notifyAndHandleAssociatedProfileDisconnection(profile, status, device);
                }
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "Device Data null");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onProfileStatusChanged(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " Device Id - "
                + deviceId + " Profile : " + profile + " status :"
                + status);
        String logParams = "deviceId=" + deviceId + ", profile=" + profile + ", status=" + status;
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_ON_PROFILE_STATUS_CHANGED_DEVICE_ID, logParams);

        if (deviceId != null && deviceId.equals(mBtProfileQueueHandler.getUserReauthenticateDevice())
                && (profile == DeviceConstants.PROFILE_HFP || profile == DeviceConstants.PROFILE_A2DP)
                && (status == DeviceConstants.ConnectionState.CONNECTED
                || status == DeviceConstants.ConnectionState.DISCONNECTED)) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_USER_REQ_HFP_A2DP_DEVICE_ID_NULL);
            mBtProfileQueueHandler.setUserReauthenticateDevice(null);
        }
        checkAndNotifyTechnicalErrorPopup(profile, status, deviceId);
        boolean disconnectionStatus = checkAndDisconnectProfile(profile, status, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_ON_PROFILE_STATUS_CHANGED_DISCONN_STATUS,
                disconnectionStatus);
        DeviceData deviceData = getDeviceData(deviceId);
        //CACDF-132242 : Update supporting profiles when the corresponding profiles are connected
        if (status == DeviceConstants.ConnectionState.CONNECTED) {
            mBluetoothProxy.checkAndUpdateSupportingProfiles(profile, deviceId, deviceData);
        }
        BluetoothDevice device = getBluetoothDeviceFromId(deviceId);
        if (deviceData != null) {
            switch (profile) {
                case DeviceConstants.PROFILE_HFP:
                case DeviceConstants.PROFILE_PBAP:
                case DeviceConstants.PROFILE_MAP:
                    forceUpdateCapabilitiesOnHfpConnection(profile, status, deviceData);
                    onPhoneProfileStatusChanged(profile, status, device, disconnectionStatus);
                    updateActivePhone(deviceData.getDeviceId(), profile, status);
                    break;
                case DeviceConstants.PROFILE_A2DP:
                case DeviceConstants.PROFILE_AVRCP:
                    onBtsaProfileStatusChanged(profile, status, device, disconnectionStatus);
                    break;
                default:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Invalid Profile : "
                            + profile);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_DEVICE_ON_PROFILE_STATUS_CHANGED_INVALID_PROFILE,
                            profile, "Invalid Profile : " + profile);
                    break;
            }
        }
        processPendingItems(profile, status, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove the DeviceData from the Device list Map.
     * @param profile : profile info
     * @param status : profile connection state
     * @param bluetoothDevice : device address of a device
     */
    public void initializeSiriEyesFreeMode(int profile, int status, BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
               "profile:" + profile + "status" + status);
        sLogUtility.info(DeviceManagerServiceLogIds
               .DEV_MGR_SRV_SIRI_INITIALIZATION_STATUS, CPM_VAL_STATUS + status + "profile" + profile);
        mBluetoothDeviceAtCommand = bluetoothDevice;
        if (profile == DeviceConstants.PROFILE_HFP && status == DeviceConstants.ConnectionState.CONNECTED) {
            if (mBluetoothDeviceAtCommand != null) {
                DeviceData deviceData = getDeviceData(mBluetoothDeviceAtCommand.getAddress());
                if (deviceData != null) {
                    int res = deviceData.isSiriAvailableOrNot();
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "siri status :" + res);
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_SIRI_STATUS, "siri_result: " + res);
                    // Avoiding initialization again if siri was called before after recieving actionsdp
                    if (res == DeviceConstants.SIRI_STATUS_DEFAULT) {
                        boolean result = this.mBluetoothProxy.getVendorStatusInfo(bluetoothDevice,
                                DeviceConstants.SIRI_XAMPL_COMMAND);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_SIRI_CMD1_XAPL, "xampl_result: " + result);
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "siri allready called");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_SIRI_ALLREADY_INIT);
                    }
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        CPM_BTDAC_NULL);
            }
        }
        if (profile == DeviceConstants.PROFILE_HFP  && status == DeviceConstants.ConnectionState.DISCONNECTED) {
            if (mBluetoothDeviceAtCommand != null) {
                DeviceData deviceData = getDeviceData(mBluetoothDeviceAtCommand.getAddress());
                if (deviceData != null) {
                    deviceData.setSiriAvailableOrNot(DeviceConstants.SIRI_STATUS_DEFAULT);
                    this.mBluetoothProxy.addDeviceToDeviceListMapWithLog(deviceData);
                    notifyDeviceDataWhenChanged(deviceData);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        CPM_BTDAC_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get siri status
     * @param device : Bluetooth device
     */
    public void initializeSiriEnableAtCommand(BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            boolean result = this.mBluetoothProxy.getVendorStatusInfo(
                    device, DeviceConstants.SIRI_APLSIRI_COMMAND);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_SIRI_CMD2_APL, "Apl_siri_result: " + result);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.SIRI_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start siri eyes free mode
     * @param device : Bluetooth device
     */
    public void initializeSiriEyeFreeAtCommand(BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            boolean result = this.mBluetoothProxy.getVendorStatusInfo(
                    device, DeviceConstants.SIRI_APLEFM_COMMAND);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_SIRI_CMD3_ENABLE, "Aplefm_siri_result: " + result);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "siri_APLEFM_command_result" + result);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.SIRI_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify siri status
     * @param device     : Bluetooth device
     * @param siriStatus : siri enabled or disabled status
     */
    public void notifySiriAvaialbleOrNot(BluetoothDevice device, int siriStatus) {
        TraceLog.entryLog();
        if (device != null) {
            String deviceId = device.getAddress();
            if (deviceId != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "siri_deviceId : " + deviceId);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_HCM_HFP_STATE_DEVICE_ADDRESS, deviceId);
                DeviceData deviceData = getDeviceData(deviceId);
                if (deviceData != null) {
                    deviceData.setSiriAvailableOrNot(siriStatus);
                    this.mBluetoothProxy.addDeviceToDeviceListMapWithLog(deviceData);
                    notifyDeviceDataWhenChanged(deviceData);
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_NNOTIFY_SIRI_DATA, "siri_data : " + deviceData);
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.SIRI_DEVICE_DATA_NULL);
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.SIRI_DEVICE_ID_NULL);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.SIRI_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialize siri eyes after recieving sdp action
     * @param bluetoothDevice : bluetooth device address
     */
    public void initializeSiriForSdp(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Xapl called from sdp search");
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_SIRI_INIT_SDP, "siri init at sdp ");
        mBluetoothDeviceAtCommand = bluetoothDevice;
        if (mBluetoothDeviceAtCommand != null) {
            boolean result = this.mBluetoothProxy.getVendorStatusInfo(bluetoothDevice,
                    DeviceConstants.SIRI_XAMPL_COMMAND);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_SIRI_CMD1_XAPL, "xampl_result: " + result);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "bluetooth device is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify siri status
     * @param phoneStatus : siri enabled or disabled status
     */
    public void notifyIphoneStatus(boolean phoneStatus, BluetoothDevice bluetoothDevice) {
        if (bluetoothDevice != null) {
            DeviceData deviceData = getDeviceData(bluetoothDevice.getAddress());
            if (deviceData != null) {
                deviceData.setAppleorNot(phoneStatus);
                this.mBluetoothProxy.addDeviceToDeviceListMapWithLog(deviceData);
                notifyDeviceDataWhenChanged(deviceData);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "notify Iphone status mbluetoothDevice is null");
        }
    }

    /**
     * @brief Method used to set iphone or android device
     * @param res : device status iphone or not
     * @param deviceId : deviceId of the devie
     */
    public void updateIphoneStatusDb(boolean res, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_INSERT_IPHONE_STATUS, "IphoneStatus " + res);
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_SIRI_INSERT_DEVICEID, "deviceId: " + deviceId);
        DeviceData deviceData = getDeviceData(deviceId);
        if (deviceData != null) {
            mDeviceListManager.updateIphoneStatusDbData(res, deviceId);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "update iphonestatus devicedata  is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_UPDATE_IPHONE_STATUS_DEVICEDATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the DeviceManagerAsyncCallImpl
     * @param serviceInterfaceListener : Instance of DeviceManagerAsyncCallImpl
     */
    public void setDeviceServiceInterfaceListener(IDeviceManagerAsyncCallListener
                                                          serviceInterfaceListener) {
        mDeviceManagerAsyncCallImpl = serviceInterfaceListener;
    }

    /**
     * @brief Method used to handle ACL state change.
     * @param action : ACL actions.
     * @param address : Bluetooth address
     */
    public void handleAclStateChange(String action, String address) {
        mBluetoothProxy.handleAclStateChange(action, address);

    }

    /**
     * @brief Method used to get the carlife supported devices
     * @return List : carlife devices
     */
    public List<DeviceData> getCarLifeSupportedDeviceList() {
        TraceLog.entryLog();
        List<DeviceData> carLifeSupportedDevices = new ArrayList<>();
        if (mConnectionManager != null) {
            carLifeSupportedDevices = mConnectionManager.getCarLifeSupportedDevices();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "getCarLifeSupportedDeviceList mConnectionManager is null");
        }
        TraceLog.exitLog();
        return carLifeSupportedDevices;
    }

    /**
     * @brief Method to get ecall proxi value
     * @return int : Proxy value of ecall
     */
    public int getSosStatus() {
        return mPhoneServiceInterface.getSosCallDetails();
    }

    /**
     * @brief Method used to send the carlife request projection status to PhoneHMI
     */
    public void sendCarLifeRequestProjectionStatusToHmi() {
        TraceLog.entryLog();
        mEventProducer.notifyCarLifeRequestStatusToHmi();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check current connected CP device is favorite or not.
     * @return : status of the same. 1 - registered, 0 - Not registered
     */
    public int getCarplayFavortieStatus() {
        TraceLog.entryLog();
        int status = DeviceServiceConstants.DEVICE_FAV_NOT_REGISTERED;
        List<DeviceData> carplayActiveDevices = getConnectedDeviceList(DeviceConstants
                .PROFILE_CAR_PLAY);
        List<String> favoriteList = mDeviceListManager.getFavoriteList();
        if (!carplayActiveDevices.isEmpty() && !favoriteList.isEmpty()) {
            for (DeviceData deviceData : carplayActiveDevices) {
                for (String favoriteDeviceId : favoriteList) {
                    if (deviceData != null && deviceData.getDeviceId().equals(favoriteDeviceId)) {
                        status = DeviceServiceConstants.DEVICE_FAV_REGISTERED;
                    }
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getFavoriteStatus status : " + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_FAV_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /** @brief Method to call setConnectionStateAndNotify from ConnectionManager
     * @param profileType : profile type as integer
     * @param deviceData :  DeviceData instance
     * @param connectionStatus : Connection state as integer
     * @param deviceId : Device id
     */
    public void setConnectionStateAndNotify(int profileType, DeviceData deviceData,
                                            int connectionStatus, String deviceId) {
        mProjectionProxy.setConnectionStateAndNotify(profileType, deviceData, connectionStatus, deviceId);
    }

    /**
     * @brief Method used to check if wireless CP active or not and have 2.4ghz support only.
     * @return boolean : Status for the same.
     */
    public boolean isWirelessCpWifeModeSupportedDeviceActive() {
        return mProjectionProxy.isWirelessCpWifeModeSupportedDeviceActive();
    }

    /**
     * @brief Disconnects current active projection
     */
    public void stopActiveProjection() {
        mProjectionProxy.stopActiveProjection();
    }

    /**
     * @brief Method to get active projection device id
     * @return String : Device id of the device
     */
    public String getActiveProjectionDeviceId() {
        String activeProjectionDeviceId = DeviceServiceConstants.STRING_EMPTY;
        if (mConnectionManager != null) {
            activeProjectionDeviceId = mConnectionManager.getActiveProjectionDeviceId();
        }
        return activeProjectionDeviceId;
    }

    /**
     * @brief Method used to get the screen transition status.
     * @return boolean : status for screen transition.
     */
    private boolean getScreenTransitionStatus() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getScreenTransitionStatus status : " + mIsAnyScreenTransitionHappened);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_GET_SCRN_TRSTN_STATUS, mIsAnyScreenTransitionHappened);
        return mIsAnyScreenTransitionHappened;
    }

    /**
     * @brief Method used to set HMI screen transition.
     * @param status : status for the same.
     */
    @Override
    public void setScreenTransitionStatus(boolean status) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "setScreenTransitionStatus status : " + status);
        mIsAnyScreenTransitionHappened = status;
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_SET_SCRN_TRSTN_STATUS, mIsAnyScreenTransitionHappened);
    }

    /**
     * @brief Method to set maximum no of devices which can be paired.
     * @param maxDeviceCount : represents the device count
     */
    private void setMaxDeviceCount(int maxDeviceCount) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "maxDeviceCount : " + maxDeviceCount);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_SET_MAX_DEVICE_COUNT, maxDeviceCount);
        mMaxDeviceCount = maxDeviceCount;
    }

    /**
     * @brief Method to get maximum no of devices which can be paired.
     * @return int : returns the device count
     */
    private int getMaxDeviceCount() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getMaxDeviceCount : " + mMaxDeviceCount);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_MAX_DEVICE_COUNT, mMaxDeviceCount);
        return mMaxDeviceCount;
    }

    /**
     * @brief Method used to reset pairing progress status so that auto-connection happen properly.
     */
    public void resetPairingProgressStatus() {
        TraceLog.entryLog();
        this.mBluetoothProxy.setPairingProgressStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Set deviceData.shouldLaunchProjection value to deviceData in DM service
     * @param deviceData : Instance of deviceData
     */
    private void updateShouldStartProjection(DeviceData deviceData) {
        if (deviceData != null && deviceData.getShouldLaunchProjection()) {
            setShouldLaunchProjection(deviceData.getDeviceId(), true);
        } else {
            // If false, ignore
        }
    }

    /**
     * @brief Set deviceData.shouldLaunchProjection variable
     * @param deviceId : Id of device
     * @param shouldLaunchProjection : If true, aapConnect extraData should be set in CMS
     */
    public void setShouldLaunchProjection(String deviceId, boolean shouldLaunchProjection) {
        DeviceData deviceData = sPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            String params = shouldLaunchProjection + DeviceServiceConstants.COMMA + deviceId;
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_SET_SHOULD_LAUNCH_PROJECTION, params);
            deviceData.setShouldLaunchProjection(shouldLaunchProjection);
            sPairedDeviceListMap.put(deviceId, deviceData);
        } else {
            // Ignore if deviceData is not present
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_SET_SHOULD_LAUNCH_PROJECTION, CPM_DEVICE_DATA_IS_NULL);
        }
    }

    /**
     * @brief Method to check whether fetch device list update is completed or NOT.
     * @return Boolean : returns true, if completed
     */
    public boolean getDeviceListFetched() {
        return mDeviceListFetched;
    }

    /**
     * @brief Method used to notify user initiated HFP connection status to PS.
     * @param deviceData : Device data object.
     */
    public void notifySwitchToHfp(DeviceData deviceData) {
        TraceLog.entryLog();
        mPhoneServiceInterface.notifyUserInitiatedConnectionStatus(deviceData, DeviceConstants.SUCCESS);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set highlight to Menubar icon and launch DM
     * @param packageName : indicates the package name
     */
    public void launchDeviceManager(String packageName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "CPM_MenuBar_FakeHighlight: " + packageName);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_MENUBAR_PCKG_NAME_BIND_STATUS,
                "packageName" + packageName + "DM_Bind_Status" + mIsDmPhoneBindStatus);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "SFH_mIsDmPhoneBindStatus: " + mIsDmPhoneBindStatus);
        /*CACDF-132128 : AIDL implementation removed since Phone app context becoming NULL sometimes.
        May be required in future. Hence not removing the code.*/
        /*CACDF-118692 : AIDL and broadcast implementation based on PhoneHMI and device manager
        bind status*/
        /*if (mIsDmPhoneBindStatus) {
            mEventProducer.notifyMenuBarHighlight(packageName);
        } else {
            mEventProducer.broadCastMenuBarHighlight(packageName);
        }*/
        mEventProducer.broadCastMenuBarHighlight(packageName);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set DM Phone bind status
     * @param bindStatus : indicates the bind status
     */
    public void setDmPhoneBindStatus(boolean bindStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "setDmPhoneBindStatus: " + bindStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_SET_DM_BIND_STATUS, bindStatus);
        mIsDmPhoneBindStatus = bindStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to fetch ECU serial number when ISM full state notified
     */
    public void fetchEcuSerialNumberIfEmpty() {
        TraceLog.entryLog();
        mBluetoothProxy.fetchEcuSerialNumberIfEmpty();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether projection requested through auto connection or not
     * @param connectionProgress : Concat string contains info. whether autoconnection or not
     * @return boolean : true if projection requested through auto connection else false
     */
    public boolean getIsProjectionAutoConnection(String connectionProgress) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtProfileQueueHandler.getIsProjectionAutoConnection(connectionProgress);
    }

    /**
     * @brief Method to set the device id of user re-authentication device
     * @param deviceId : Device Id of user re-authentication device
     */
    public void setUserReauthenticateDevice(String deviceId) {
        TraceLog.entryLog();
        mBtProfileQueueHandler.setUserReauthenticateDevice(deviceId);
        TraceLog.exitLog();
    }

    /**
     * Callback class to receive ConnectionManagerServiceCallbacks.
     */
    private class ConnectionManagerServiceCallback extends IConnectionManagementServiceCallback.Stub {

        /**
         * Integer storing Device id
         */
        int mDeviceId;
        /**
         * Integer storing action performed when requesting projection
         */
        int mAction;

        /**
         * Boolean to check the request is first or not
         */
        boolean mFirstRequest = true;

        /**
         * Integer to store the second action
         */
        int mSecondAction;

        /**
         * @brief Constructor
         * @param deviceId : Device Id
         * @param action   : Action performed when requesting projection
         */
        public ConnectionManagerServiceCallback(int deviceId, int action, int secondAction) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId
                    + "], action = [" + action + "]");
            this.mDeviceId = deviceId;
            this.mAction = action;
            this.mSecondAction = secondAction;
            TraceLog.exitLog();
        }

        /**
         * @brief Method invoked when Projection process finishes.
         * @param status : Type of Projection status performed
         * @throws RemoteException : throws RemoteException
         */
        @Override
        public void onFinish(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceId=" + mDeviceId + ", status=" + status);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_SERVICE_CALL_BACK_ON_FINISH_STATUS,
                   new Integer[]{mDeviceId, status, mFirstRequest ? 1 : 0, mSecondAction});
            if (mConnectionManager != null) {
                mConnectionManager.unSetProjectionRequestOngoingDevice(mDeviceId);
                if (status == Constants.SUCCESS_STATUS) {
                    mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mDeviceId,
                            status, DeviceServiceConstants.ProjectionType.WIRELESS);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "SUCCESS_STATUS");
                    // update projection status
                    // CACDF-128185 : active capability should notify to HMI before connection update.
                    mConnectionManager.checkAndUpdateProjectionConnectionStatus(mDeviceId, status, mAction);
                    handleProjectionRequestCallback(mDeviceId, status, mConnectionManager
                            .getProfileFromAction(mAction));
                    checkPendingUserProjectionRequests();
                    mDeviceInformationList.clear();
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "FAILURE_STATUS");
                    boolean isProjectionRequested = false;
                    if (mFirstRequest) {
                        mFirstRequest = false;
                        if (mSecondAction != DeviceServiceConstants.DEVICE_PRESENT_STATUS_NONE) {
                            if (mConnectionManager.checkDeviceHasCapability(mDeviceId, mSecondAction)) {
                                // CACSS-12771: Send additional parameters for wireless AA Connection
                                if (mSecondAction
                                        == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE) {
                                    mConnectionManager.createRequestReason(mDeviceId,
                                            DeviceServiceConstants.RequestReason.USER_REQUEST);
                                } else if (mSecondAction
                                        == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO) {
                                    mConnectionManager.createRequestReason(mDeviceId,
                                            DeviceServiceConstants.RequestReason.AUTO_LAUNCH);
                                } else {
                                    sLogUtility.info(DeviceManagerServiceLogIds
                                            .CPM_SERVICE_CALL_BACK_ON_FINISH_STATUS_NOT_WIFI_AA);
                                }
                                isProjectionRequested = true;
                                mConnectionManager.requestProjectionByType(mDeviceId, mSecondAction, this);
                            } else {
                                // Device have no capability. Do not request projection.
                            }
                        } else {
                            // Invalid second action. Do not request projection.
                        }
                    } else {
                        // Second request also failed. Do not request projection again.
                    }
                    sLogUtility.info(DeviceManagerServiceLogIds.CMS_CALL_BACK_PROJECTION_FAILED,
                            "mFirstRequest : " + mFirstRequest
                                    + " isProjectionRequested : " + isProjectionRequested);
                    //CACDF-145962 : Clear last active projection if last mode projection failed.
                    if (!isProjectionRequested) {
                        if (mPersonalAccountManager != null) {
                            Map<String, Object> lastActiveDevice = mPersonalAccountManager.getLastActiveState();
                            if (lastActiveDevice != null && !lastActiveDevice.isEmpty()) {
                                boolean isProjectionLastActive = isAnyProjectionActive(lastActiveDevice);
                                sLogUtility.info(DeviceManagerServiceLogIds.CPM_CALL_BACK_IS_PROJECTION_LAST_ACTIVE,
                                        "isProjectionLastActive : " + isProjectionLastActive);
                                // Clear Last active state if projection is last
                                // active and currently no projection is active
                                if (isProjectionLastActive && !isAnyProjectionActive()) {
                                    clearLastActiveState();
                                }
                            } else {
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .CMS_CALL_BACK_LAST_MODE_PROJECTION_NOT_AVAILABLE);
                            }
                        } else {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PERSONAL_ACCOUNT_MANAGER_NULL");
                            sLogUtility.warn(DeviceManagerServiceLogIds.PERSONAL_ACCOUNT_MANAGER_NULL);
                        }
                        clearQueueAndConnectBtForCp();
                    } else {
                        // Do not clear queue or connect carplay if projection is requested
                    }
                    // update projection status
                    mConnectionManager.checkAndUpdateProjectionConnectionStatus(mDeviceId, status, mAction);
                }

            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Clear queue with device Id and check if last request was carplay. If it was, then HFP, A2DP should be
         *        connected
         */
        private void clearQueueAndConnectBtForCp() {
            clearConnectionProgressForDevice(mDeviceId);
            // CACAQ-15570 If CarPlay lastmode request failed, then HFP, A2DP should be connected for the device
            // instead of connecting USB connected devices
            if (mAction == DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO
                    || mAction == DeviceServiceConstants.RequestAction.EV_START_CARPLAY_AUTO) {
                DeviceData deviceData = getDeviceDataFromDevId(mDeviceId);
                if (deviceData != null && deviceData.getDeviceId() != null) {
                    String btAddress = deviceData.getDeviceId();
                    mBluetoothProxy.addConnectHfpToQueue(btAddress, false);
                    mBluetoothProxy.addConnectA2dpToQueue(btAddress, false);
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.CPM_CMSC_ON_FINISH_NULL_DEVICE);
                }
            } else {
                // Do not connect HFP/A2DP if this is not last mode request
                removeFirstItemFromInformationList(mDeviceId);
            }
        }
    }

    /**
     * Callback for notifying about Projection request completion
     */
    private class StopProjectionAndRemoveCallback extends IConnectionManagementServiceCallback.Stub {

        /**
         * Connection manager id
         */
        private int mConnectionManagerId;
        /**
         * Operation of projection request
         */
        private int mOperation;

        /**
         * @brief Constructor of {@link StopProjectionAndRemoveCallback}
         * @param connectionManagerId : Connection Manager Id
         * @param operation : Projection operation
         */
        public StopProjectionAndRemoveCallback(int connectionManagerId, int operation) {
            this.mConnectionManagerId = connectionManagerId;
            this.mOperation = operation;
        }

        /**
         * @brief Invoked when request projection request is complete
         * @param status : Status of request
         * @throws RemoteException throws RemoteException
         */
        @Override
        public void onFinish(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_VAL_STAT + status + "]");
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManagerId = ["
                    + mConnectionManagerId + "]");
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mOperation = [" + mOperation + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .STOP_PROJECT_AND_REMOVE_CALL_BACK_ON_FINISH_STATUS,
                    CPM_VAL_STATUS + status,
                    "mConnectionManagerId: " + mConnectionManagerId);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .STOP_PROJECT_AND_REMOVE_CALL_BACK_ON_FINISH_OPERATION, "mOperation: " + mOperation);

            DeviceData deviceData = getDeviceDataFromDevId(mConnectionManagerId);
            if (mOperation != DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE
                    && status != Constants.SUCCESS_STATUS
                    && deviceData != null) {
                // CACDF-151470 : Remove HFP and A2DP connection request in queue,
                // if projection stop request is failed.
                handleHfpBtsaRequestsInQueue(deviceData.getDeviceId());
            }

            // ConnectionManagerId to set default value
            mStopProjectionDeletedDeviceId = DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID;
            if (mConnectionManager != null) {
                //update projection status
                mConnectionManager.checkAndUpdateProjectionConnectionStatus(mConnectionManagerId, status, mOperation);
                // Fix for CACDF-93599
                // on eCall started, HFP & BTSA disconnection request were removed from queue.
                handleProjectionStopCallBack(mConnectionManagerId, DeviceServiceConstants
                        .HANDLE_PROJECTION_REQUEST_STATUS_ONE, mConnectionManager
                        .getProfileFromAction(mOperation));

                mConnectionManager.unSetProjectionRequestOngoingDevice(mConnectionManagerId);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "status success");
                // to get the current projection type. Wired or wireless.
                String type = mConnectionManager.getCurrentProjectionType(mOperation);
                if (status == Constants.SUCCESS_STATUS) {
                    mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mConnectionManagerId,
                            status, type);
                }
                mConnectionManager.removeDeviceFromConnectionManagerList(mConnectionManagerId);

                //CACDF-73850 : Stop CL projection if CL supported device deleted.
                //No need to update add device button if CL device deleted.
                if (mOperation != DeviceServiceConstants.RequestAction
                        .EV_STOP_CARLIFE_FORCE) {
                    updateAddDeviceButtonState(true);
                }
                checkPendingUserProjectionRequests();
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .STOP_PROJECT_AND_REMOVE_CALL_BACK_ON_FINISH_CONNECTION_MANAGER_NULL);
            }

            if (deviceData != null && status == Constants.SUCCESS_STATUS) {
                String deviceId = deviceData.getDeviceId();
                // Restart unpair sequence
                processUnPairRequest(deviceId);
            } else {
                setLastRemovedDeviceId(null);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEVICE_DATA_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_SPARCB_OF_DEVICE_DATA);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to handle stop projection request callback
     * @param connectionManagerDeviceId : deviceId from CMS
     * @param status : represents the result of request.
     * @param profile : represents the profile requested
     */
    private void handleProjectionStopCallBack(int connectionManagerDeviceId, int status,
                                              int profile) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_STOP_FINISH_CALLBACK,
                new Integer[]{connectionManagerDeviceId, status, profile});
        TraceLog.log(DeviceServiceConstants.TAG,
                "Stop Finish : conMgrId : " + connectionManagerDeviceId
                        + " status: " + status
                        + " profile: " + profile);
        //clear current projection request
        clearConnectionProgressForDevice(connectionManagerDeviceId);
        DeviceData deviceData = getDeviceDataFromDevId(connectionManagerDeviceId);
        TraceLog.log(DeviceServiceConstants.TAG, CPM_DEV_DATA + deviceData);
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            if (status != Constants.SUCCESS_STATUS) {
                //if status is failed, process pending items in queue
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "STOP FAILURE_STATUS");
                processPendingItems(profile, DeviceConstants.ConnectionState.DISCONNECTED, deviceId);
            } else {
                //do nothing.
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Callback class to receive ConnectionManagerServiceCallbacks for auto connection requests.
     */
    private class ConnectionManagerServiceCallbackAutoConnection
            extends IConnectionManagementServiceCallback.Stub {

        /**
         * Integer storing Device id
         */
        int mDeviceId;
        /**
         * Integer storing action performed when requesting projection
         */
        int mAction;

        /**
         * @brief Constructor
         * @param deviceId : Device Id
         * @param action : Action performed when requesting projection
         */
        public ConnectionManagerServiceCallbackAutoConnection(int deviceId, int action) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_DEV_ID_VAL + deviceId
                    + "], action = [" + action + "]");
            this.mDeviceId = deviceId;
            this.mAction = action;
            TraceLog.exitLog();
        }

        /**
         * @brief Method invoked when Projection process finishes.
         * @param status : Type of Projection status performed
         * @throws RemoteException : throws RemoteException
         */
        @Override
        public void onFinish(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CPM_VAL_STAT + status + "]");
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceId = [" + mDeviceId + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_MANAGER_SERVICE_CALL_BACK_AUTO_CONNECTION_ON_FINISH_STATUS,
                    CPM_VAL_STATUS + status, "mDeviceId:" + mDeviceId);
            if (mConnectionManager != null) {
                mConnectionManager.unSetProjectionRequestOngoingDevice(mDeviceId);
                //update projection status
                mConnectionManager.checkAndUpdateProjectionConnectionStatus(mDeviceId, status, mAction);
                String type = mConnectionManager.getCurrentProjectionType(mAction);
                if (status == Constants.SUCCESS_STATUS) {
                    // CACDF-128185 : active capability should notify to HMI before connection update.
                    mConnectionManager.notifyActiveProjectionModeCapabilitiesChanged(mDeviceId, status, type);
                }
                handleProjectionRequestCallback(mDeviceId, status, mConnectionManager.getProfileFromAction(mAction));
                checkPendingUserProjectionRequests();
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CONN_POLICY_MANAGER_CONN_MANAGER_IS_NULL);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_MANAGER_SERVICE_CALL_BACK_AUTO_CONNECTION_ON_FINISH_CONNECTION_MANAGER_IS_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to check call status change based on carlife
     * @param callDataList : Active call data list.
     */
    public void onCallStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onCallStatusChanged = list "
                + "size ::[" + callDataList.size() + "] list :: " + callDataList);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_CALL_LIST_SIZE, callDataList.size());
        //CACAQ-10631 : Carlife - Switch to native screen on active call
        boolean isInvoked = false;
        for (CallData callData : callDataList) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onCallStatusChanged = "
                    + "status :: [" + callData.getCallStatus() + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CPM_CALL_STATUS, callData.getCallStatus());
            if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                    && !isMultiCall(callDataList) && !isMultipleTerminateReceived(callData)) {
                mPreviousCallData = callData;
                int disconnectionCause = callData.getCallDisconnectionCause();
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "disconnectionCause = ["
                        + disconnectionCause + "]");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_CALL_DISCONNECTION_CAUSE, disconnectionCause);
                if (disconnectionCause == DisconnectCause.ERROR
                        && getHfpConnectionStatus(callData.getDeviceId())
                        == DeviceConstants.ConnectionState.CONNECTED) {
                    mDisconnectionCauseList.add(callData.getDeviceId());
                } else {
                    //CACDF-71860 : If DM received terminated status with DisconnectionCause
                    //value other than 1(ERROR) then remove the device from mDisconnectionCauseList
                    mDisconnectionCauseList.remove(callData.getDeviceId());
                    checkAndBringClScreenToFront(callData.getDeviceId());
                }
            } else if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                    && mDisconnectionCauseList.contains(callData.getDeviceId())) {
                // CACDF-71860 : Consider the second disconnection with
                // DisconnectCause.ERROR as actual disconnect.
                mDisconnectionCauseList.remove(callData.getDeviceId());
                checkAndBringClScreenToFront(callData.getDeviceId());

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onCallStatusChanged = "
                        + "Multi call or multiple call terminate received.");
            } else {
                // Do Nothing
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Other call state");
            }

            if (!mIsPreviousCallStatusDialOrHold && (callData.getCallStatus() == CallData
                            .CALL_STATE_ACTIVE || callData.getCallStatus() == CallData
                            .CALL_STATE_DIALING)) {
                boolean status = ifActiveCallNeedToIgnore(callData);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "ifActiveCallNeedToIgnore status :: " + status);
                if (!status && !isInvoked) {
                    mProjectionProxy.checkAndCloseCarlifeScreen();
                    isInvoked = true;
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "No need to close CL screen");
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_NO_NEED_TO_CLOSE_CL);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Previous state dial or hold or active !!!");
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_PREV_STATE_DIAL_OR_HOLD_ACTIV);
            }

            if (callData.getCallStatus() == CallData.CALL_STATE_HOLD || callData
                    .getCallStatus() == CallData.CALL_STATE_DIALING || callData
                    .getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                if (!mPreviousCallStateList.contains(callData.getCallId())) {
                    mPreviousCallStateList.add(callData.getCallId());
                    mIsPreviousCallStatusDialOrHold = true;
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "mPreviousCallStateList :: " + mPreviousCallStateList);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "mIsPreviousCallStatusDialOrHold set to true");
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_PREV_STATE_TRUE);
                }
            } else if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                if (!mPreviousCallStateList.isEmpty() && mPreviousCallStateList
                        .contains(callData.getCallId())) {
                    Iterator<Integer> it = mPreviousCallStateList.iterator();
                    while (it.hasNext()) {
                        int value = it.next();
                        if (value == callData.getCallId()) {
                            it.remove();
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            "unwanted terminate !!!");
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_UNWANTED_TERMINATE);
                }
                mIsPreviousCallStatusDialOrHold = false;
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "Other call state :: " + callData.getCallStatus());
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_OTHER_CALL_STATE,
                        callData.getCallStatus());
            }
        }
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                "mPreviousCallStateMap :: " + mPreviousCallStateList);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_IS_PREVIOUS_CALL_STATUS,
                 mIsPreviousCallStatusDialOrHold);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mIsPreviousCallStatusDialOrHold = ["
                + mIsPreviousCallStatusDialOrHold + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if multiple calls are present or not.
     * @param callDataList : Calldata list.
     * @return boolean : status.
     */
    private boolean isMultiCall(List<CallData> callDataList) {
        TraceLog.entryLog();
        boolean status = false;
        if (!callDataList.isEmpty() && callDataList
                .size() > DeviceServiceConstants.INDEX_ONE) {
            for (CallData callData : callDataList) {
                if (callData != null && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                        || callData.getCallStatus() == CallData.CALL_STATE_HOLD)) {
                    status = true;
                }
            }
        }
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "isMultiCall = "
                + "status :: [" + status + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_IS_MULTI_CALL, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief : Method used to check whether multiple termination received or not.
     * @param callData : Call data.
     * @return boolean : status for multiple call termination.
     */
    private boolean isMultipleTerminateReceived(CallData callData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PreviousCallData = "
                + mPreviousCallData + "CurrentCallData = " + callData);
        boolean status = false;
        if (mPreviousCallData.equals(callData)) {
            status = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isMultipleTerminateReceived = "
                + "status :: " + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_IS_MULTI_TERMINATE, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to bring CL screen to front.
     * @param deviceId : device id.
     */
    private void checkAndBringClScreenToFront(String deviceId) {
        TraceLog.entryLog();
        mProjectionProxy.checkAndBringClScreenToFront(deviceId, getScreenTransitionStatus());
        setScreenTransitionStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if current active call status need to ignore.
     * @param callData : Instance of call data.
     * @return boolean : status
     */
    private boolean ifActiveCallNeedToIgnore(@NonNull CallData callData) {
        TraceLog.entryLog();
        boolean status = false;
        String deviceId = callData.getDeviceId();
        int callStatus = callData.getCallStatus();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ifActiveCallNeedToBeIgnored : "
                + "deviceId = [" + deviceId + "]" + "callStatus = [" + callStatus + "]");
        if (callStatus == CallData.CALL_STATE_ACTIVE
                && mDisconnectionCauseList.contains(deviceId)) {
            status = true;
            mDisconnectionCauseList.remove(deviceId);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ifActiveCallNeedToBeIgnored : "
                + "status = [" + status + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IGNORE_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Checks whether a deviceId is present in excluded list for auto-connection
     * @param deviceId : BT address of a device
     * @return true if device is present in excluded list
     */
    @Override
    public boolean isExcludedListContains(String deviceId) {
        return isAddedToExcludedList(deviceId);
    }

    /**
     * @brief Method used to get stopProjectionDeletedDeviceID
     * @return int : returns stopProjectionDeletedDeviceID
     */
    @Override
    public int getStopProjectionDeletedDeviceId() {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CPM_STOP_PROJECTION_REQUEST_ONGOING_ON_CONNECTION_MANAGER_ID, "mStopProjectionDeletedDeviceId : "
                + mStopProjectionDeletedDeviceId);
        return mStopProjectionDeletedDeviceId;
    }

    /**
     * @brief Checks whether a deviceId is present in excluded list for auto-connection
     * @param deviceId : BT address of a device
     * @return true if device is present in excluded list
     */
    @Override
    public boolean isAddedToExcludedList(String deviceId) {
        return mExcludedList.contains(deviceId);
    }

    /**
     * @brief This method invoked to remove least used device
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    public void performClickYesMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_performClickYesMaxPaired_isWired : "
                + isWired);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_performClickYesMaxPaired_deviceId: "
                + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_CLICK_YES_MAX_PAIRED_IS_WIRED, isWired);
        if (deviceId != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_CLICK_YES_MAX_PAIRED_DEV_ID, deviceId);
            // Perform actions related to wired and wireless connections
            if (!isWired) {
                performActionClickYesMaxPaired(deviceId);
            } else {
                int connectionManagerDevId = Integer.parseInt(deviceId);
                DeviceData deviceData = getDeviceDataFromDevId(connectionManagerDevId);
                if (DeviceUtility.isType2TempDevice(deviceData)) {
                    //FRCR-1424:If user choose Yes from replace popup, delete least used device
                    // and make the type 2 temp device as permanent and return OK for
                    // startOobPairing API callback
                    deviceData.setDeviceType(DeviceConstants.DEVICE_PERM);
                    addDevice(deviceData);
                    mProjectionProxy.startOobPairingCallback(true, connectionManagerDevId);
                } else if (mConnectionManager != null) {
                    DeviceInformation deviceInfo = mConnectionManager.getDeviceInfo(connectionManagerDevId);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_performClickYesMaxPaired_connmagrid : "
                            + connectionManagerDevId);
                    mConnectionManager.requestProjectionWired(Integer.parseInt(deviceId), deviceInfo);
                } else {
                    // Do nothing
                }
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_PERFORM_CLICK_YES_MAX_PAIRED_DEV_ID_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "perform_click_yes_dev Id is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to remove least used device
     * @param deviceId : represents the deviceId of newly paired device
     */
    private void performActionClickYesMaxPaired(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_ACTION_CLICK_YES_MAX_PAIRED);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_perform_click_yes_max_paired");
        if (deviceId != null) {
            BluetoothDevice device = getBluetoothDeviceFromId(deviceId);
            String deviceName = DeviceServiceConstants.CONST_EMPTY;
            if (device != null) {
                deviceName = (device.getName() == null
                        || DeviceServiceConstants.CONST_EMPTY.equals(device.getName()))
                        ? DeviceServiceConstants.DEFAULT_BLUETOOTH_DEVICE_NAME : device.getName();
                deviceId = device.getAddress();
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "perform_click_yes_dev_name  : "
                    + deviceName);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "perform_click_yes_dev_id  : "
                    + deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_ACTION_CLICK_YES_MAX_PAIRED_DEV_NAME,
                    "DevName[" + deviceName + "] DevId: " + deviceId);
            DeviceData deviceData = new DeviceData();
            deviceData.setDeviceId(deviceId);
            deviceData.setBluetoothAddress(deviceId);
            deviceData.setDeviceName(deviceName);
            bondStateBondBonded(device, deviceData, deviceId);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_PERFORM_ACTION_CLICK_YES_MAX_PAIRED_DEV_ID_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "dev Id is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to perform actions if ActionUuid is received
     * @param isActionUuidReceived : checks whether actionUuid received or not
     * @param device : Bluetooth device instance to get newly paired device details
     */
    private void performActionUuidReceived(boolean isActionUuidReceived, BluetoothDevice device) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_IS_ACTION_UUID_RECEIVED,
                isActionUuidReceived);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CPM_action_uuid_received:"
                + isActionUuidReceived);
        if (isActionUuidReceived && device != null) {
            updateSupportedProfiles(device);
            updateProfileStateOnSupportConfirmed(device);
            // Check HFP connection status and connect, if pairing was started from HU
            mBluetoothProxy.checkAndConnectHfpAfterPairing(device.getAddress());
            mBluetoothProxy.unsetCurrentBondingDevice(device.getAddress());
            if (mConnectionManager != null) {
                mConnectionManager.notifyDevicePaired(device);
            } else {
                updatePairSuccessStatus(device);
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        "mConnectionManager is null");
            }
            // Notify HFP support to DMM
            mProjectionProxy.notifyBtSupportToDmm(device.getAddress());
        } else {
            updateProfileStateOnSupportConfirmed(device);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked so that newly paired device is not added
     *        and least used device is not removed
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    public void performClickNoMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_performClickNoMaxPaired_isWired : "
                + isWired);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_performClickNoMaxPaired_deviceId: "
                + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_CLICK_NO_MAX_PAIRED_IS_WIRED, isWired);
        if (deviceId != null) {
            // Perform actions related to wired and wireless connections
            if (!isWired) {
                performActionClickNoMaxPaired(deviceId);
            } else {
                int connectionManagerDevId = Integer.parseInt(deviceId);
                DeviceData deviceData = getDeviceDataFromDevId(connectionManagerDevId);
                //FRCR-1424:If user choose No from replace popup, return NOK for startOobPairing API callback
                if (DeviceUtility.isType2TempDevice(deviceData)) {
                    mProjectionProxy.startOobPairingCallback(false, connectionManagerDevId);
                } else if (mConnectionManager != null) {
                    mConnectionManager.removeDeviceFromConnectionManagerList(connectionManagerDevId);
                } else {
                    // Do nothing
                }
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_PERFORM_CLICK_NO_MAX_PAIRED_DEV_ID_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "perform_click_no_dev Id is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked so that newly paired device is not added
     *        and least used device is not removed
     * @param deviceId : represents the deviceId of newly paired device
     */
    private void performActionClickNoMaxPaired(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_ACTION_CLICK_NO_MAX_PAIRED);
        if (deviceId != null) {
            BluetoothDevice device = getBluetoothDeviceFromId(deviceId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_perform_action_click_no_dev_Id : "
                    + deviceId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cpm_perform_action_click_no_dev : "
                    + device);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_PERFORM_ACTION_CLICK_NO_MAX_PAIRED_DEV_ID, deviceId);
            mIsPairingFailureRequired = false;
            deleteDevice(device);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_PERFORM_ACTION_CLICK_NO_MAX_PAIRED_DEV_ID_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "dev Id is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to perform actions if bond state receive BOND_BONDED
     * @param device : Bluetooth device for getting bluetooth paired device name.
     * @param deviceData : DeviceData data name from BluetoothDevice object.
     * @param deviceId : Device Address.
     */
    private void bondStateBondBonded(BluetoothDevice device, DeviceData deviceData, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bondStateBondBonded : " + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_BONDSTATE_BONDBONDED_DEVICEID, deviceId);
        mIsBonding = false;
        //CACDF-48795 - Fix for pairing progress cancel timer issue.
        mCurrentBondingDeviceForNormalPairing = DeviceServiceConstants.CONST_EMPTY;
        mEventProducer.notifyBondBondedToHmi(deviceId);
        actionStateBonded();
        if (getDeviceData(deviceId) == null) {
            /**
             * CACDF -20079: if user press Cancel button in pairing Progress screen, then
             *               device should be deleted froperformActionUuidReceivedm HU and should not be added to
             *               device list also.
             */
            if (!mStopBtPairing) {
                deviceData = addDeviceToDeviceListMap(deviceData);
                if (deviceData != null) {
                    addDevice(deviceData);
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.CPM_DEVICE_DATA_NULL);
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_NOT_ADDED_TO_LIST);
            }
            //CACDF-104787 : to prevent unnecessary display of PU0473. do not remove
            // already known wireless capability of projection request ongoing device
        } else if (!isProjectionRequestOngoingForDevice(deviceId)) {
            mProjectionProxy.removeAndUpdateWirelessCapability(deviceId);
        } else {
            //do nothing
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_BONDSTATE_BONDBONDED_ONGOING_REQUEST);
        }
        //method to identify Iphone or Android based on vendor Id
        mBluetoothProxy.sdpSearch(device);
        //CACAQ-9249 - Platform sequence change. If user received action UUID before Bonded
        // state, then DM need to update supporting profile and notify to HMI
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mIsActionUuidReceived: "
                + mIsActionUuidReceived);
        performActionUuidReceived(mIsActionUuidReceived, device);
        //CACAQ-9249 - End.

        mLastPairingStatus = DeviceConstants.LAST_PAIRING_STATUS_SUCESS;
        mDeviceListManager.addLastPairingStatus(deviceId, mLastPairingStatus);
        mEventProducer.notifyPairedDeviceListChanged();
        mLastPairRequestedId = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Sends broadcast notifying HMI about Max_device_paired
     * @param leastUsedDeviceName : device name of least used device
     * @param leastUsedDeviceId : device Id of least used device
     * @param newDeviceId : device Id of newly added device
     * @param isWired : represents whether the connection is wired or wireless
     */
    public void sendMaxPairedDevicePopup(String leastUsedDeviceName, String leastUsedDeviceId,
                                         String newDeviceId, boolean isWired) {
        TraceLog.entryLog();
        mEventProducer.sendMaxPairedDevicePopup(leastUsedDeviceName, leastUsedDeviceId, newDeviceId, isWired);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if Max. device is paired and request popup
     * @param deviceInfo : Instance of DeviceInformation.
     * @param deviceId : device Id of newly connected device
     * @param leastUsedDevice : device Id of least used device
     * @return true if device list has max. paired devices and 16th device to be connected is wired
     */
    public boolean checkIfMaxPaired(DeviceInformation deviceInfo, int deviceId, String leastUsedDevice) {
        TraceLog.entryLog();
        boolean isMaxPaired = false;
        if (mConnectionManager != null) {
            String deviceAddress = mConnectionManager.getBluetoothAddress(deviceInfo);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkIfMaxPaired_deviceAddress : "
                    + deviceAddress);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_IF_MAX_PAIRED_DEV_ADDRESS, deviceAddress);
            //CACDF-147438,FRCR-1424:Condition added to check device already
            // added to db is iPod.
            // Conditions to check if max. devices are paired
            /*Here condition is, if iPod device already added to DB is connected again
            with carPlay capability, then max device condition should return TRUE.
            Similary if the same iPod device already added to DB is connected again
            with iPod capabilities only. then max device condition should return FALSE.
            */
            if (leastUsedDevice != null && (!isDeviceInDb(deviceId)
                    || (mProjectionProxy.isIpodDevice(deviceId)
                    && !mProjectionProxy.isIpodDeviceInfo(deviceInfo)))
                    && !(sPairedDeviceListMap.containsKey(deviceAddress))) {
                isMaxPaired = true;
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_CONNECTION_MANAGER_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHECK_IF_MAX_PAIRED, isMaxPaired);
        TraceLog.exitLog();
        return isMaxPaired;
    }

    /**
     * @brief This method will trigger when the current
     *        system time has changed.
     */
    @Override
    public void notifySystemTimeChanged() {
        TraceLog.entryLog();
        if (mAutoConnectionTimer != null) {
            cancelAutoConnectionTimer();
            startTimer();
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_NOTIFY_SYSTEM_TIME_CHANGED_AUTO_TIMER_RESET);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_NOTIFY_SYSTEM_TIME_CHANGED_TIMER_NULL);
        }
        //If HUName timer is already running, cancel the timer and start it again
        if (mBluetoothProxy.getHuNameTimerInstance() != null) {
            mBluetoothProxy.cancelBtHuNameTimer();
            mBluetoothProxy.startBtHuNameTimer();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_SYSTEM_TIME_CHANGED_HU_NAME_TIMER_NULL);
        }
        if (mBtProfileQueueHandler.getQueueProcessingTimerInstance() != null) {
            mBtProfileQueueHandler.cancelTimer();
            mBtProfileQueueHandler.startTimer(mBtProfileQueueHandler.isProjectionProcessing());
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_SYSTEM_TIME_CHANGED_QUEUE_PROCESS_TIMER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get User Requested Projection profile.
     * @return int : Return User Requested Projection profile type.
     */
    public int getUserRequestedProjectionProfile() {
        return mProjectionProxy.getUserRequestedProjectionProfile();
    }

    /**
     * @brief Method to check and send projection switch intent to DMM
     * @param intentAction : intent action
     */
    public void sendSwitchIntentToDmm(String intentAction) {
        mProjectionProxy.sendSwitchIntentToDmm(intentAction);
    }

    /**
     * @brief Method used for setting the phonebook access permission.
     * @param deviceData : Represents the device data.
     * @param profile : Reperesents the profile type.
     * @param status : Represents the profile connection status.
     * @param bluetoothDevice : Represents the address of a device.
     */
    private void initiatePbapAccessPermission(DeviceData deviceData, int profile,
                                              int status, BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "profile: " + profile + " status: " + status);
        if (profile == DeviceConstants.PROFILE_HFP && status == DeviceConstants.ConnectionState.CONNECTED) {
            this.mBluetoothProxy.setPhonebookAccessPermission(bluetoothDevice);
            deviceData.setPbapPermissionStatus(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to reset status of Wifi_AA projection request from MD
     * @param isProjectionRequestFromMd : status of Wifi_AA projection request from MD.
     */
    public void setWifiAaProjectionRequestFromMd(boolean isProjectionRequestFromMd) {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_SET_IS_PROJECTION_REQUEST_FROM_MD,
                isProjectionRequestFromMd);
        mIsWifiAaProjectionRequestFromMd = isProjectionRequestFromMd;
    }

    /**
     * @brief Method to check whether Wifi_AA projection request is from MD or not
     * @return boolean : returns true if Wifi_AA projection request is from MD.
     */
    public boolean getIsWifiAaProjectionRequestFromMd() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getIsWifiAAProjectionRequestFromMd : "
                + mIsWifiAaProjectionRequestFromMd);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_IS_PROJECTION_REQUEST_FROM_MD,
                mIsWifiAaProjectionRequestFromMd);
        return mIsWifiAaProjectionRequestFromMd;
    }

    /**
     * @brief This method invoked when wireless Android Auto projection requested from MD
     * @param connectionManagerId : DeviceId of the projection requested device
     */
    public void startWifiAaFromMd(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CPM startWifiAaFromMd deviceId "
                + connectionManagerId);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_START_WIFI_AA_FROM_MD, connectionManagerId);
        DeviceData deviceData = getDeviceDataFromDevId(connectionManagerId);
        // If Ecall not in progress, Device not in charge only mode, if projection not
        // active or projection request not ongoing for same device or another device,
        // if wifi_aa capability found then process wifi_AA projection request from MD
        if (deviceData != null && mConnectionManager != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mIsECallIsInProgress: "
                    + mIsECallIsInProgress + " ChargeOnlyMode: " + deviceData.getChargeOnlyMode()
                    + " isAnyProjectionActive: " + isAnyProjectionActive() + " isAnyProjectionRequestOngoing: "
                    + mConnectionManager.isAnyProjectionRequestOngoing());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_START_WIFI_AA_FROM_MD_CONDITIONS,
                    new Integer[]{mIsECallIsInProgress
                            ? DeviceServiceConstants.DEFAULT_VALUE_ONE
                            : DeviceServiceConstants.DEFAULT_VALUE, deviceData.getChargeOnlyMode()
                        ? DeviceServiceConstants.DEFAULT_VALUE_ONE
                            : DeviceServiceConstants.DEFAULT_VALUE, });
            if (!mIsECallIsInProgress && !deviceData.getChargeOnlyMode()
                    && !isAnyProjectionActive() && !mConnectionManager.isAnyProjectionRequestOngoing()
                    && mProjectionProxy.isWifiAndroidAutoSupported(deviceData)) {
                if (mDeviceInfotainmentStateManager != null
                        && !mDeviceInfotainmentStateManager.isSystemSleepOrStandby()) {
                    setWifiAaProjectionRequestFromMd(true);
                    // Enable projection in settings
                    if (!mProjectionProxy.isProjectionEnabled(deviceData)
                            && mDeviceManagerAsyncCallImpl != null) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "startWifiAaFromMd changeProfileEnableStatus");
                        mDeviceManagerAsyncCallImpl
                                .changeProfileEnableStatus(deviceData.getDeviceId(), DeviceConstants
                                        .PROFILE_ANDROID_AUTO, true, false);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                "startWifiAaFromMd mDeviceManagerAsyncCallImpl is null or Projection enabled");
                    }
                    addConnectionRequestToQueue(String.valueOf(connectionManagerId),
                            DeviceServiceConstants.PROFILE_TYPE_ANDROID_AUTO,
                            DeviceConstants.ConnectionState.CONNECTED, false,
                            DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRELESS,
                            false, false,
                            DeviceServiceConstants.STRING_EMPTY);
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "startWifiAaFromMd blocked while system in "
                            + "SLEEP/STANDBY state or mDeviceInfotainmentStateManager is null");
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .CPM_START_WIFI_AA_FROM_MD_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY,
                            connectionManagerId);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "startWifiAaFromMd Rejected");
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_START_WIFI_AA_FROM_MD_REJECTED);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "startWifiAaFromMd : deviceData is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_START_WIFI_AA_FROM_MD_DEVICE_DATA_NULL, connectionManagerId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting the global DND status.
     * @param globalDndStatus : Represents the global DND status.
     */
    public void updateGlobalDndStatus(boolean globalDndStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "updateGlobalDndStatus_globalDndStatus : " + globalDndStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_UPDAT_GLOBAL_DND, mGlobalDndStatus);
        mGlobalDndStatus =  globalDndStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to check whether it is the last active projection device id
     * @param deviceId : Address of Device
     * @return Boolean : true if last mode device
     */
    public boolean isLastModeDevice(int deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_ID, deviceId);
        //To check if any projection was active before last shutdown or not
        Map<String, Object> mapLastActiveDevice = null;
        boolean isLastModeDevice = false;
        if (mPersonalAccountManager != null) {
            mapLastActiveDevice = mPersonalAccountManager.getLastActiveState();
            if (mapLastActiveDevice != null && !mapLastActiveDevice.isEmpty()) {
                int connectionManagerDevId = (int) mapLastActiveDevice.get(
                        DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID);
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_CONNECTION_MANAGER_DEVICE_ID, connectionManagerDevId);
                if (connectionManagerDevId == deviceId) {
                    isLastModeDevice = true;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mPersonalAccountManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHECK_LAST_PROJECTION_ACTIVE_PERSONAL_ACCOUNT_MANAGER,
                    "mPersonalAccountManager is null");
        }
        return  isLastModeDevice;
    }

    /**
     * @brief Function used by DMM to notify OOB pairing
     * @param startOobPairingCallback : instance of IStartOobPairingCallback
     * @param deviceId : DeviceId of the device which OOB pairing started
     */
    public void startOoBPairing(IStartOobPairingCallback startOobPairingCallback, int deviceId) {
        String leastUsedDevice = getLeastUsedDevice();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_START_OOB_PAIRING, deviceId);
        mProjectionProxy.startOoBPairing(startOobPairingCallback, deviceId, leastUsedDevice);
    }

    /**
     * @brief Function used to identify device is Ipod Device from Device Information
     * @param deviceInfo : Instance of DeviceInformation
     * @return boolean:true if device is Ipod
     */
    public boolean isIpodDeviceInfo(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        boolean isIpod = mProjectionProxy.isIpodDeviceInfo(deviceInfo);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_IPOD, isIpod);
        TraceLog.exitLog();
        return isIpod;
    }

    /**
     * @brief Method used to get Pairing progress
     * @return boolean : If Pairing is in progress it will return true otherwise false.
     */
    public boolean getPairingProgress() {
        TraceLog.entryLog();
        boolean pairingProgress = this.mBluetoothProxy.getPairingProgressStatus();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_PAIRING_PROGRESS, pairingProgress);
        TraceLog.exitLog();
        return pairingProgress;
    }

    /**
     * @brief Method to remove HFP and BTSA request in queue.
     * @param connectedDeviceId  : Device Id from device data.
     */
    public void handleHfpBtsaRequestsInQueue(String connectedDeviceId) {
        TraceLog.entryLog();
        mBtProfileQueueHandler.handleHfpBtsaRequestsInQueue(connectedDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify pairing success status to HMI after 20 sec timeout.
     * @param btAddress : Bluetooth device id.
     */
    public void notifyPairingSuccessAfterTimeout(String btAddress) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CPM_PAIRING_SUCCESS_TIMER_FINISHED,
                " BtAddress : " + btAddress
                        + " mIsActionUuidReceived " + mIsActionUuidReceived);
        if (!mIsActionUuidReceived) {
            notifyPairingSuccessStatus(btAddress,
                    DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID);
        } else {
            mIsActionUuidReceived = false;
            mIsUuidsPresent = false;
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Pairing Success Timer finished and"
                            + " ActionUuid already received...");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_PAIRING_SUCCESS_TIMER_FINISHED_UUID_ALREADY_RECEIVED);
        }
        TraceLog.exitLog();
    }
}
