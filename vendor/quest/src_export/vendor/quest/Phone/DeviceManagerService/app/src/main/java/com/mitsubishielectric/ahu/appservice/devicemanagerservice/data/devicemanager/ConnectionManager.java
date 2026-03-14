/**
 * @file        ConnectionManager.java
 * @brief       Class handles the Connection Management operations and logic.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.BluetoothProxy.UUID_IAP2;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.INTEGER_FALSE;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.INTEGER_TRUE;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.hardware.usb.UsbDevice;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionManagerEventHandler;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerData;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceUtility;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.LastModeTimer;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Class handles the Connection Management operations and logic.
 */
public class ConnectionManager {

    /**
     * Constant for repeating literal 'mContext is null'.
     */
    private static final String CM_CONTEXT_NULL = "mContext is null";

    /**
     * Constant for repeating literal 'mCmsManager is null'.
     */
    private static final String CM_CMS_MANAGER_NULL = "mCmsManager is null";

    /**
     * Constant for repeating literal 'Invalid type : '.
     */
    private static final String CM_INVALID_TYPE = "Invalid type : ";

    /**
     * Constant for repeating literal 'deviceId = ['.
     */
    private static final String CM_DEVICE_ID = "deviceId = [";

    /**
     * Constant for repeating literal 'deviceInfo.getCapabilities = ['.
     */
    private static final String CM_DEV_INFO_GET_CAPABILITY = "deviceInfo.getCapabilities = [";

    /**
     * Constant for repeating literal 'deviceInformation is null'.
     */
    private static final String DEVICE_INFORMATION_IS_NULL = "deviceInformation is null";

    /**
     * Constant for repeating literal 'mProjectionRequestOngoingDevices = ['.
     */
    private static final String CM_PROJ_REQ_ONG_DEV = "mProjectionRequestOngoingDevices = [";

    /**
     * Constant for repeating literal '], status = ['.
     */
    private static final String CM_STATUS = "], status = [";

    /**
     * Constant for repeating literal 'deviceData is null'.
     */
    private static final String CM_DEVICE_DATA_NULL = "deviceData is null";

    /**
     * Constant for repeating literal 'deviceInformation = '.
     */
    private static final String CM_DEVICE_INFO = "deviceInformation = ";

    /**
     * Constant for repeating literal 'profile = ['.
     */
    private static final String CM_PROFILE = "profile = [";

    /**
     * Constant for repeating literal 'deviceInfo is null'.
     */
    private static final String CM_DEV_INFO_NULL = "deviceInfo is null";

    /**
     * Constant for repeating literal 'capabilities is null'.
     */
    private static final String CM_CAP_NULL = "capabilities is null";

    /**
     * Constant for repeating literal 'deviceInfo = ['.
     */
    private static final String CM_DEV_INFO = "deviceInfo = [";

    /**
     * Constant for repeating literal 'connectionManagerId = ['.
     */
    private static final String CM_CONN_MGR_ID = "connectionManagerId = [";

    /**
     * Constant for repeating literal 'No Receivers found'.
     */
    private static final String CM_NO_RCVR_FOUND = "No Receivers found";

    /**
     * Constant for repeating literal 'capabilities = ['.
     */
    private static final String CM_CAPABILITIES = "capabilities = [";

    /**
     * Constant for repeating literal 'is null'.
     */
    private static final String CM_IS_NULL = "is null";

    /**
     * Constant for repeating literal '], operation = ['.
     */
    private static final String CM_OPERATION = "], operation = [";

    /**
     * Constant for repeating literal 'mCmsManager is null '.
     */
    private static final String CM_CMS_MGR_NULL = "mCmsManager is null ";

    /**
     * Constant for repeating literal 'device has capability'.
     */
    private static final String CM_DEV_HAS_CAP = "device has capability";

    /**
     * Constant for repeating literal 'Calling onFinish manually'.
     */
    private static final String CM_FINISH_MANUALLY = "Calling onFinish manually";

    /**
     * Constant for repeating literal 'connectionManagementServiceCallback is null'.
     */
    private static final String CMSC_NULL = "connectionManagementServiceCallback is null";

    /**
     * Constant for repeating literal 'Unhandled connection type'.
     */
    private static final String CM_UNHANDLED_CONN_TYPE = "Unhandled connection type";

    /**
     * Constant for repeating literal 'Connection type '.
     */
    private static final String CM_CONN_TYPE = "Connection type ";

    /**
     * Constant for repeating literal ' capability = '.
     */
    private static final String CM_CAPABILITY = ", capability = ";

    /**
     * Constant for repeating literal 'deviceList.size '.
     */
    private static final String CM_DEV_LIST_SIZE = "deviceList.size ";

    /**
     * Constant for repeating literal 'case not handled'.
     */
    private static final String CM_CASE_NOT_HNDLD = "case not handled";

    /**
     * String constant for repeating log variable
     */
    private static final String LOG_NULL_CPM = "mConnectionPolicyManager is null";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
    /**
     * String Constant to use in TraceLog
     */
    private static final String DEVICE_INFO_NULL = "DEVICE_INFO_NULL";

    /**
     * Used for keeping wired connections if device connected before 5 second
     */
    private ArrayList<DeviceInformation> mPendingWiredDeviceInfoList = new ArrayList<>();
    /**
     * Instance of ConnectionManagementService.
     */
    private ConnectionManagementServiceManager mCmsManager;
    /**
     * Instance of ConnectionServiceManagerCallbacks.
     */
    private IConnectionServiceManagerCallbacks mConnectionManagerCallbacks;
    /**
     * Instance of {@link Context}
     */
    private Context mContext;
    /**
     * Instance of {@link ConnectionPolicyManager}
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Handler instance to handle broadcast messages from callbacks.
     */
    private DeviceManagerServiceImpl mDsInterface;

    /**
     * List of devices for which projection request is ongoing
     */
    private CopyOnWriteArrayList<Integer> mProjectionRequestOngoingDevices = new CopyOnWriteArrayList<>();
    /**
     *
     */
    private List<Integer> mProjectionActiveDevicesFromCms = new ArrayList<>();

    /**
     * Handler instance to handle connection manager sequence from callbacks.
     */
    private ConnectionManagerEventHandler mConnectionManagerEventHandler;

    /**
     * variable to store object of PhoneServiceEventListener
     */
    private final ConnectionManagementServiceListener mCmsEventListener;

    /**
     * Used for keeping unknown connection type devices
     */
    private ArrayList<DeviceInformation> mDeviceWithUnknownConnectionType = new ArrayList<>();

    /**
     * Used for scheduling HFP disconnection timer task
     */
    private Timer mHfpDisconnectTimer;

    /**
     * Used for disconnecting HFP after delay
     */
    private HfpDisconnectTimerTask mHfpDisconnectTimerTask;

    /**
     * Variable to denote the Wireless CP supported device wifi modes
     */
    private int mSupportedWifiMode = Constants.WifiModes.WIFI_MODE_NONE;

    /**
     * Variable to denote carlife projection retry request count
     */
    private int mCarLifeRequestCount = DeviceServiceConstants.DEFAULT_VALUE;

    /**
     * Used for checking request projection called or not when on_finish failure status is 11
     * If true request projection is called  otherwise false.
     */
    private boolean mProjectionRequestCalled = false;

    /**
     * TimerTask to handle device deletion after force cap updating
     */
    private ForceCapUpdateTask mForceCapUpdateTask = null;

    /**
     * Timer to handle device deletion after force cap updating
     */
    private Timer mForceCapUpdateTimer = null;

    /**
     * Instance of periodic runner.
     */
    private ScheduledFuture<?> mPeriodicCmsRebindingRunner = null;

    /**
     * Variable for CMS bind count.
     */
    private int mCmsRebindCount = DeviceServiceConstants.DEFAULT_INDEX_ZERO;

    /**
     * Timer to handle pairing success timer.
     */
    private Timer mPairingSuccessTimer = null;

    /**
     * ConnectionManagerId to set sucess timer.
     */
    private int mPairingSucessDeviceId = DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID;

    /**
     * Variable to identify if START_SWITCH_TO_CL intent is send to DMM .
     * If true START_SWITCH_TO_CL is already sent to DMM.
     */
    private boolean mIsStartSwitchToClIntentSend = false;

    /**
     * Variable to identify if START_REQUEST_REASON_TO_MD value is send to CMS.
     * If true START_REQUEST_REASON_TO_MD is already sent to CMS.
     */
    private boolean mIsStartRequestReasonToMdSend = false;

    /**
     * Variable to identify if PING_TIMEOUT value is received while wireless AA connection.
     * If true PING_TIMEOUT error code is received.
     */
    private boolean mIsPingTimeOutReceived = false;

    /**
     * Backup variable to store AapConnect value
     */
    private String mAapConnectValueBackup = DeviceServiceConstants.AAP_CONNECT_DEFAULT_VALUE;

    /**
     * Hash map containing request reason to MD
     */
    private ConcurrentHashMap<Integer, String> mRequestReasonMap = new ConcurrentHashMap<>();

    /**
     * Hash map instance of projection request ongoing devices
     */
    private ConcurrentHashMap<Integer, Integer> mProjectionRequestOngoingProfileMap = new ConcurrentHashMap<>();

    /**
     * Used for checking CP request projection called or not when max device paired
     * If true request projection is called  otherwise false.
     */
    private boolean mCpProjectionRequestCalledMaxDevice = false;

    /**
     * BroadcastReceiver to receive broadcast to rebind to CMS
     */
    private BroadcastReceiver mCmsBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mCmsBroadcastReceiver Intent :"
                    + intent);
            registerToCms();
            TraceLog.exitLog();
        }
    };


    /**
     * @brief Constructor of {@link ConnectionManager}
     * @param context : Instance of {@link Context}
     * @param connectionPolicyManager : Instance of {@link ConnectionPolicyManager}
     */
    public ConnectionManager(Context context, ConnectionPolicyManager connectionPolicyManager,
                             DeviceManagerServiceImpl dsInterface) {
        TraceLog.entryLog();
        mContext = context;
        this.mDsInterface = dsInterface;
        this.mConnectionPolicyManager = connectionPolicyManager;
        this.mConnectionManagerCallbacks = connectionPolicyManager;
        mConnectionManagerEventHandler = new ConnectionManagerEventHandler(this);
        mCmsEventListener = new ConnectionManagementServiceListener(mConnectionManagerEventHandler);
        registerToCms();
        registerCmsIntentFilter();
        TraceLog.exitLog();
    }

    /**
     * @brief Register IntentFilter for mCmsBroadcastReceiver
     */
    private void registerCmsIntentFilter() {
        TraceLog.entryLog();
        if (mContext != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "registerCmsIntentFilter");
            IntentFilter intentFilter = new IntentFilter(Const.CMS_RESTART_ACTION_INTENT);
            mContext.registerReceiver(mCmsBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Register to CMS again due to process killing
     */
    private void registerToCms() {
        TraceLog.entryLog();
        boolean cmsBindStatus = bindCmsService();
        //CACDF-79688 : rebind CMS for 5 times.
        if (!cmsBindStatus) {
            ScheduledExecutorService mCmsRebindScheduler =
                    Executors.newScheduledThreadPool(DeviceServiceConstants.DEFAULT_VALUE_ONE);
            final Runnable task = new Runnable() {
                public void run() {
                    mCmsRebindCount++;
                    boolean bindStatus = bindCmsService();

                    if (mCmsRebindCount == DeviceServiceConstants.CMS_REBIND_COUNT
                            || bindStatus) {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "CMS rebind, tried 5 times or cms bind success");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .CM_FIVE_TIMES_REBIND_TRIED_OR_SUCCESS);
                        mPeriodicCmsRebindingRunner.cancel(true);
                        mPeriodicCmsRebindingRunner = null;
                        mCmsRebindCount = DeviceServiceConstants.DEFAULT_INDEX_ZERO;
                    }
                }
            };
            mPeriodicCmsRebindingRunner = mCmsRebindScheduler.scheduleAtFixedRate(task,
                    DeviceServiceConstants.DEFAULT_VALUE_TWO,
                    DeviceServiceConstants.DEFAULT_VALUE_TWO, TimeUnit.SECONDS);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "CMS bind success");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CM_CMS_BIND_SUCCESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind CMS service.
     * @return boolean: status for bind.
     */
    private boolean bindCmsService() {
        TraceLog.entryLog();
        boolean bindStatus =  false;
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        IBinder cmsBinder = extSrvManager.getService(Const.CMS_SERVICE);
        if (cmsBinder != null) {
            ConnectionManagementServiceManager.setBinder(cmsBinder);
            mCmsManager = ConnectionManagementServiceManager.getInstance();
            if (mCmsManager != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.CM_BIND_CMS_SERVICE);
                bindStatus = true;
                mCmsManager.registerListener(mCmsEventListener);
                sLogUtility.info(DeviceManagerServiceLogIds.CM_BIND_CMS_REGISTER_LISTER);
                mCmsManager.registerService(
                        Constants.InteractionServiceIdentificator.DEVICE_MANAGER, mDsInterface);
                mSupportedWifiMode = mCmsManager.getSupportedWirelessModesList();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "register to cms");
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "cmsBinder is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_RTC_CMS_BINDER_NULL);
        }
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "cmsBinder status"
                + bindStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_RTC_CMS_BINDER_STATUS, bindStatus);
        TraceLog.exitLog();
        return bindStatus;
    }

    /**
     * @brief Function used to notify the connection management service handler.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyCmsHandler(int type, HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type + ", "
                    + "hashmap = " + hashMap.toString());
            sLogUtility.info(
                    DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_CMS_HANDLER_NOTIFY_TYPE,
                    type);
            DeviceManagerData deviceManagerData;
            switch (type) {
                case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_USB_ATTACH:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CMS_ON_USB_ATTACH_KEY_DATA);
                    notifyUsbDeviceAttach(deviceManagerData.getDeviceIdInt(),
                            deviceManagerData.getUsbDevice(), deviceManagerData.getRoleType(),
                            deviceManagerData.getPortNumber());
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_USB_DEATTACH:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CMS_ON_USB_DEATTACH_KEY_DATA);
                    notifyUsbDeviceDetach(deviceManagerData.getDeviceIdInt(),
                            deviceManagerData.getUsbDevice(), deviceManagerData.getRoleType(),
                            deviceManagerData.getPortNumber());
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_REQUEST_CAPABILITIES_UPDATE:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CMS_ON_REQUEST_CAPABILITIES_UPDATE_KEY_DATA);
                    notifyRequestCapabilitiesUpdate(deviceManagerData.getDeviceIdInt(),
                            deviceManagerData.getProjectionCallback());
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE_KEY_DATA);
                    notifyRequestCapabilitiesUpdateDone(deviceManagerData.getDeviceIdInt(),
                            deviceManagerData.getStatus());
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_LIST:
                    DeviceEvent deviceEvent = (DeviceEvent) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CMS_CHANGED_DEVICE_LIST_KEY_DATA);
                    changedDeviceList(deviceEvent);
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_STATUS:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CMS_CHANGED_DEVICE_STATUS_KEY_DATA);
                    changedDeviceStatus(deviceManagerData.getDeviceIdInt(),
                            deviceManagerData.getReason(), deviceManagerData.getDeviceInfo());
                    break;

                default:
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_CMS_HANDLER_NOTIFY_INVALID_TYPE,
                            type, CM_INVALID_TYPE + type);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            CM_INVALID_TYPE + type);
                    break;
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_NOTIFY_CMS_HASHMAP_NULL,
                    "ConnectionManager.notifyCmsHandler hashMap value is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notifies when a USB usbDevice is connected.
     *        Event < Attached usbDevice [Dev:A] >
     * @param deviceId : is the number of usbDevice in the deviceList
     * @param usbDevice : is a {@link UsbDevice} which is attached
     * @param isRoleSwitchOrReset : this flag will be true if
     *        USB Role Switch or USB reset processes are active
     * @param portNumber : media hub port number
     */
    public void notifyUsbDeviceAttach(int deviceId, UsbDevice usbDevice, boolean isRoleSwitchOrReset, int portNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId
                + "], isRoleSwitchOrReset = [" + isRoleSwitchOrReset + "], portNumber = [" + portNumber + "])");
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_CMS_NOTIFY_USB_ATTACH,
                new Integer[]{deviceId, (isRoleSwitchOrReset ? 1 : 0), portNumber});
        if (mCmsManager != null) {
            DeviceInformation deviceInfo = mCmsManager.getDeviceInformation(deviceId);
            if (mConnectionManagerCallbacks != null && usbDevice != null
                    && !isRoleSwitchOrReset && deviceInfo != null) {
                DeviceData deviceData = mConnectionPolicyManager.getDeviceDataFromDevId(deviceId);
                if (deviceData != null) {
                    mConnectionManagerCallbacks.notifyUsbDeviceAttached(deviceData);
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_INFO_GET_CAPABILITY
                        + deviceInfo.getCapabilities() + "]");
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onUsbDeviceAttach"
                        + " event ignored");
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_CMS_NOTIFY_USB_ATTACH_CAP,
                        "" + deviceInfo.getCapabilities());
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManagerCallbacks or usbDevice is null "
                        + "or isRoleSwitchOrReset is true or deviceInfo is null ");
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_N_USB_DA_DEVICE_INFO_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_N_USB_DA_MCMS_MANAGER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Notifies when a USB device is disconnected
     *        Event &lt;Detached device [Dev:A]&gt;
     * @param deviceId : is the number of device in the deviceList
     * @param device : is a {@link UsbDevice} which is detached
     * @param isRoleSwitchOrReset : this flag will be true if
     *        USB Role Switch or USB reset processes are active
     * @param portNumber : media hub port number
     */
    private void notifyUsbDeviceDetach(int deviceId, UsbDevice device, boolean isRoleSwitchOrReset, int portNumber) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_ON_USB_DETACH_DEVICE_ID,
                new Integer[]{deviceId, isRoleSwitchOrReset ? INTEGER_TRUE : INTEGER_FALSE, portNumber});
        // If isRoleSwitchOrReset is true, then actual USB detach is not happening. In that case, DM should not process
        // this event
        if (device != null && !isRoleSwitchOrReset) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    CM_DEVICE_ID + deviceId + "], Serial no = ["
                            + "] isRoleSwitchOrReset " + isRoleSwitchOrReset
                            + "], portNumber = [" + portNumber + "])");
            int profile = getProjectionActiveWiredDeviceProfile(deviceId);
            mConnectionPolicyManager.onUsbDeviceDetached(deviceId);
            if (profile != DeviceServiceConstants.INVALID_OPERATION) {
                mConnectionPolicyManager.notifyProjectionProfileDisconnected(profile, deviceId);
            }
            sendUsbDetachEventToPopup(deviceId);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Device is null");
        }
    }

    /**
     * @brief Notify about changes and device list. This callback will be called when a
     *        new device added or existent removed .
     * @param deviceEvent : Contains details about device event
     */
    private void changedDeviceList(DeviceEvent deviceEvent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceEvent = [" + deviceEvent + "]");
        if (deviceEvent != null) {
            int deviceId = deviceEvent.getDeviceId();
            int reason = deviceEvent.getReason();
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_LIST,
                    new Integer[]{deviceId, reason});
            DeviceInformation deviceInformation = deviceEvent.getDeviceInformation();
            if ((reason != DeviceServiceConstants.INVALID_OPERATION)
                    && ((reason & Constants.ChangedStatusReason.DEVICE_MERGED) != 0)
                    && ((reason & Constants.ChangedStatusReason.DEVICE_REMOVED) != 0)) {
                // device merged and removed. update and/or remove device
                if (mConnectionManagerCallbacks != null && deviceInformation != null) {
                    if (deviceInformation.getExtraData().containsKey(Constants.DeviceInfoKey.MERGED_TO)) {
                        // updating BT address of MERGE_TO device
                        String stringDeviceId = deviceInformation.getExtraData(Constants.DeviceInfoKey.MERGED_TO);
                        try {
                            int connectionManagerId = Integer.parseInt(stringDeviceId);
                            String bluetoothAddress = getBluetoothAddress(deviceInformation);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_LIST_MERGED_TO,
                                    new Integer[]{connectionManagerId});
                            mConnectionManagerCallbacks.updateBluetoothAddress(connectionManagerId, bluetoothAddress);
                        } catch (NumberFormatException numberFormatException) {
                            TraceLog.exceptionLog("id parse", numberFormatException);
                        }
                    }
                    if (deviceInformation.getExtraData().containsKey(Constants.DeviceInfoKey.MERGED_FROM)) {
                        // removing MERGE_FROM device from DB
                        String stringDeviceId = deviceInformation.getExtraData(Constants.DeviceInfoKey.MERGED_FROM);
                        try {
                            int connectionManagerId = Integer.parseInt(stringDeviceId);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_LIST_MERGED_FROM,
                                    new Integer[]{connectionManagerId});
                            mConnectionManagerCallbacks.removeDeviceFromDb(connectionManagerId);
                        } catch (NumberFormatException numberFormatException) {
                            TraceLog.exceptionLog("id parse", numberFormatException);
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManagerCallbacks or "
                            + DEVICE_INFORMATION_IS_NULL);
                }
            } else if (reason != DeviceServiceConstants.INVALID_OPERATION
                    && (reason & Constants.ChangedStatusReason.DEVICE_REMOVED) != 0) {
                // device removed. remove device from our db
                mConnectionManagerCallbacks.removeDeviceFromDb(deviceEvent.getDeviceId());
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "unhandled reason");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceEvent is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify about Device Status Change.
     * @param deviceId : Device Address.
     * @param reason : Reason from Device Status Change.
     * @param deviceInfo : Device information.
     *
     */
    public void changedDeviceStatus(int deviceId, int reason, DeviceInformation deviceInfo) {
        synchronized (this) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + "], reason = ["
                    + reason + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_STATUS,
                    new Integer[]{deviceId, reason});
            if (mCmsManager != null) {
                if (deviceInfo != null) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_INFO_GET_CAPABILITY
                            + deviceInfo.getCapabilities() + "], deviceInfo.getActiveCapabilities = ["
                            + deviceInfo.getActiveCapabilities() + "]");
                    if (reason != DeviceServiceConstants.INVALID_OPERATION
                            && (reason & DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_CAPABILITY) != 0) {
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_STATUS_CAP,
                                "" + deviceInfo.getCapabilities());
                        int connectionType = getConnectionType(deviceInfo);
                        if (connectionType == DeviceServiceConstants.ConnectionType.USB
                                || isIpodProjectionRequired(deviceInfo)) {

                            String newDeviceId = String.valueOf(deviceId);
                            String leastUsedDevice = mConnectionPolicyManager.getLeastUsedDevice();
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cm_least_used_device"
                                    + leastUsedDevice);
                            //FRCR-1424:If wired CP capability received during max device,
                            // max device popup will not show instead projection will connect directly
                            //CACDF-147430,FRCR-1424:Don't show max device paired popup for iPod device
                            if (mConnectionPolicyManager.isIpodDeviceInfo(deviceInfo)
                                    || isIpodProjectionRequired(deviceInfo)) {
                                sLogUtility.info(DeviceManagerServiceLogIds.CM_IPOD_PROJECTION);
                                requestProjectionWired(deviceId, deviceInfo);
                            } else {
                                if (mConnectionPolicyManager.checkIfMaxPaired(deviceInfo, deviceId, leastUsedDevice)) {
                                    if (deviceInfo.getCapabilities()
                                            .contains(DeviceServiceConstants.Capability.CARPLAY)) {
                                        sLogUtility.info(DeviceManagerServiceLogIds
                                                .CM_WIRED_CARPLAY_CONNECTED_MAX_DEVICE_CASE);
                                        setCpProjectionRequestCalledMaxDevice(true);
                                        requestProjectionWired(deviceId, deviceInfo);
                                    } else {
                                        // CACAQ-10805 : Max. Paired device popup when
                                        // device list is full during wired cases.
                                        sLogUtility.info(DeviceManagerServiceLogIds
                                                .CM_REMOVE_LEAST_USED_DEVICE, leastUsedDevice);
                                        showMaxDevicePairedPopup(newDeviceId);
                                    }
                                } else {
                                    requestProjectionWired(deviceId, deviceInfo);
                                }
                            }
                        } else if (connectionType == DeviceServiceConstants.ConnectionType.BLUETOOTH) {
                            if (isNewCapabilityFoundOrNewDevice(deviceInfo, connectionType)) {
                                mConnectionManagerCallbacks.onBluetoothDeviceCapabilitiesChanged(deviceInfo);
                                checkAndCancelPairingSuccessTimer(deviceId);
                            }
                        } else if (isCarLifeCapabilityFoundInRearPort(deviceInfo)) {
                            /* Add information of CarLife supported device connected in rear port */
                            addDeviceInfoToDb(deviceInfo);
                        } else {
                            mDeviceWithUnknownConnectionType.add(deviceInfo);
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "Invalid Connection type " + connectionType);
                        }
                    }
                    if (reason != DeviceServiceConstants.INVALID_OPERATION
                            && (reason & DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_ACTIVE_CAPABILITY) != 0) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                CM_PROJ_REQ_ONG_DEV
                                        + mProjectionRequestOngoingDevices + "]");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_STATUS_ACT_CAP,
                                "" + deviceInfo.getActiveCapabilities());
                        if (isProjectionRequestOngoing(deviceId)) {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection "
                                    + "request ongoing. reason 2 ignored");
                        } else {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "no projection "
                                    + "request ongoing. proceeding reason 2");
                            mConnectionManagerCallbacks.updateSupportingProfiles(deviceInfo);
                            notifyActiveProjectionModeCapabilitiesChanged(deviceId,
                                    Constants.SUCCESS_STATUS, DeviceServiceConstants.ProjectionType.WIRELESS);
                        }
                    }
                    if (reason != DeviceServiceConstants.INVALID_OPERATION
                            && (reason & DeviceServiceConstants.ChangedReason.NOTIFY_CHANGED_NAME) != 0) {
                        updateDeviceName(deviceInfo);
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFO_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        "mConnectionManagementService is null");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to check and cancel pairing success timer.
     * @param deviceId : Device Address.
     */
    private void checkAndCancelPairingSuccessTimer(int deviceId) {
        TraceLog.entryLog();
        //For AA this timer is started to block pairing success status for one second
        if (mPairingSuccessTimer != null && deviceId == mPairingSucessDeviceId
                && mConnectionManagerCallbacks != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "checkAndCancelPairingSuccessTimer timer cancelled");
            sLogUtility.info(DeviceManagerServiceLogIds.CM_SUCCESS_TIMER_CANCELLED);
            mPairingSuccessTimer.cancel();
            mPairingSuccessTimer.purge();
            mPairingSuccessTimer = null;
            mPairingSucessDeviceId = DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID;
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceId);

            if (deviceData != null) {
                mConnectionManagerCallbacks.notifyPairingSuccessStatus(deviceData.getBluetoothAddress(),
                        deviceId);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "checkAndCancelPairingSuccessTimer deviceData null");
                sLogUtility.info(DeviceManagerServiceLogIds.CM_SUCCESS_TIMER_DEV_DATA_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "checkAndCancelPairingSuccessTimer no need to cancel timer");
            sLogUtility.info(DeviceManagerServiceLogIds.CM_SUCCESS_TIMER_NOT_CANCELLED);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check CarLife capability found or not
     *        while connecting the device in rear port
     * @param deviceInfo : Instance of DeviceInformation
     * @return true if CarLife capability found
     */
    private boolean isCarLifeCapabilityFoundInRearPort(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        boolean isCarLifeCapabilityFound = false;
        if (deviceInfo != null) {
            int connectionManagerDeviceId = deviceInfo.getId();
            String portType = getDevicePortType(connectionManagerDeviceId);
            Set<String> capabilities = deviceInfo.getCapabilities();
            if ((capabilities != null) && ((DeviceServiceConstants.USB_TYPE_REAR.equals(portType)
                    || DeviceServiceConstants.USB_TYPE_UNKNOWN.equals(portType))
                    && capabilities.contains(DeviceServiceConstants.Capability.CARLIFE))) {
                isCarLifeCapabilityFound = true;
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_IS_CARLIFE_CAPABILITY_FOUND,
                isCarLifeCapabilityFound);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isCarLifeCapabilityFound " + isCarLifeCapabilityFound);
        TraceLog.exitLog();
        return isCarLifeCapabilityFound;
    }

    /**
     * @brief Method to check iPod projection request required
     * @param deviceInfo : Instance of DeviceInformation
     * @return true if device is connected in rear port and has ipod capability
     */
    public boolean isIpodProjectionRequired(DeviceInformation deviceInfo) {
        boolean isIPodProjectionRequired = false;
        if (deviceInfo != null) {
            int connectionManagerDevId = deviceInfo.getId();
            String portType = getDevicePortType(connectionManagerDevId);
            Set<String> capabilities = deviceInfo.getCapabilities();
            if (capabilities != null) {
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_MANAGER_IS_IPOD_REQUIRED_CAPABILITIES,
                        capabilities.toString());
                //If usb port type is REAR/UNKNOWN and has ipod capability
                //Then ipod projection is required
                if (capabilities.contains(DeviceServiceConstants.Capability.IPOD)
                        && (DeviceServiceConstants.USB_TYPE_REAR.equals(portType)
                        || DeviceServiceConstants.USB_TYPE_UNKNOWN.equals(portType))) {
                    isIPodProjectionRequired = true;
                }
            }
        }
        return isIPodProjectionRequired;
    }

    /**
     * @brief Notify all listeners than they should provide infomration to update device capabilities.
     *       If operation was done then listeners should invoke callback and pass status.
     * @param deviceId is the id of DeviceInformation for capabilities update
     * @param callback should be called then capabilities update will be done.
     */
    private void notifyRequestCapabilitiesUpdate(int deviceId, IConnectionManagementServiceCallback callback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + "]");
        if (callback != null) {
            try {
                callback.onFinish(Constants.SUCCESS_STATUS);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("RemoteException", exception);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_CM_NOTIFY_REQUEST_CAPABILITIES_REMOTE_EXCEPTION,
                        exception.toString(), "RemoteException");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "IConnectionManagementServiceCallback is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify status of operation. Will send successful status
     *        only if all listeners pass successful result to the requestCapabilitiesUpdate's callback.
     * @param deviceId : is the id of DeviceInformation which should be updated.
     * @param status : is a status of the operation.
     */
    private void notifyRequestCapabilitiesUpdateDone(int deviceId, int status) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CM_NOTIFY_REQUEST_CAPABILITIES_UPDATE_DONE,
                new Integer[]{deviceId, status});
        TraceLog.log(Log.INFO, "", "DM:DVM notifyRequestCapabilitiesUpdateDone deviceId="
                + deviceId + ", status=" + status);
        if (isForceCapUpdating(deviceId)) {
            if (mForceCapUpdateTask != null) {
                mForceCapUpdateTask.setDeviceId(DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID);
            }
            runAndCancelForceCapUpdateTimer();
        } else {
            // Force cap update not ongoing for device
        }
        mConnectionPolicyManager.checkAndContinueLastMode(deviceId, getDeviceInfo(deviceId));
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + CM_STATUS + status + "]");
        boolean shouldContinuePairing = true;
        shouldContinuePairing = getCapabilitiesFromCms(deviceId, status, shouldContinuePairing);
        if (shouldContinuePairing && mConnectionManagerCallbacks != null) {
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceId);
            if (deviceData != null) {
                String btAddress = deviceData.getDeviceId();
                mConnectionManagerCallbacks.notifyPairingSuccessStatus(btAddress, deviceId);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifying pairing success status");
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "shouldContinuePairing is false or "
                    + "mConnectionManagerCallbacks is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Cancel the timer if running, execute the timer task if active.
     */
    public void runAndCancelForceCapUpdateTimer() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM runAndCancelTimer");
        sLogUtility.info(DeviceManagerServiceLogIds.RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER, "entry");
        if (mForceCapUpdateTask != null) {
            mForceCapUpdateTask.run();
            mForceCapUpdateTask = null;
            sLogUtility.info(DeviceManagerServiceLogIds.RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER, "executed");
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM runAndCancelTimer executed");
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER_TASK_NULL);
        }
        if (mForceCapUpdateTimer != null) {
            mForceCapUpdateTimer.cancel();
            mForceCapUpdateTimer = null;
            sLogUtility.info(DeviceManagerServiceLogIds.RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER, "cancelled");
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM runAndCancelTimer cancelled");
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER_NULL);
        }
    }

    /**
     * @brief Set device to delete after force cap update process is complete
     * @param device : Instance of @{@link BluetoothDevice}
     */
    public void setDeviceToDelete(BluetoothDevice device) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM setDeviceToDelete " + device);
        if (mForceCapUpdateTask != null) {
            mForceCapUpdateTask.setDeviceToDelete(device);
        } else {
            // No TimerTask running
            sLogUtility.info(DeviceManagerServiceLogIds.CM_SET_DEVICE_TO_DELETE_NO_TIMER);
        }
    }

    /**
     * @brief Function used to get mIsPingTimeOutReceived
     * @return boolean: True if PING_TIMEOUT error is received
     */
    public boolean isPingTimeOutErrorReceived() {
        return mIsPingTimeOutReceived;
    }

    /**
     * @brief Function used to set mIsPingTimeOutReceived
     * @param isPingTimeOutReceived : contains value of mIsPingTimeOutReceived
     */
    public void setPingTimeOutErrorReceived(boolean isPingTimeOutReceived) {
        this.mIsPingTimeOutReceived = isPingTimeOutReceived;
    }

    /**
     * TimerTask to delete device after force cap update process
     */
    public class ForceCapUpdateTask extends TimerTask {

        /**
         * Bluetooth device to invoke remove bond
         */
        private BluetoothDevice mDeviceToDelete;

        /**
         * Id of Device in which force cap update is ongoing
         */
        private int mDeviceId;

        /**
         * @brief Init BluetoothDevice and set force cap updating device
         * @param deviceId : Device id in which force cap update is ongoing
         */
        public ForceCapUpdateTask(int deviceId) {
            mDeviceToDelete = null;
            mDeviceId = deviceId;
        }

        /**
         * @brief Returns force cap update ongoing device
         * @return integer : device id
         */
        public int getDeviceId() {
            return mDeviceId;
        }

        /**
         * @brief Set force cap update ongoing device
         * @param deviceId : device id of force cap update ongoing device
         */
        public void setDeviceId(int deviceId) {
            mDeviceId = deviceId;
        }

        /**
         * @brief Set BluetoothDevice to delete when timer expires
         * @param bluetoothDevice : Instance of BluetoothDevice
         */
        public void setDeviceToDelete(BluetoothDevice bluetoothDevice) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM ForceCapUpdateTask.setDeviceToDelete "
                    + bluetoothDevice);
            if (bluetoothDevice != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.FORCE_CAP_UPDATE_TIMER_TASK_SET_DELETE_DEVICE,
                        bluetoothDevice.getAddress());
                mDeviceToDelete = bluetoothDevice;
            } else {
                // bluetoothDevice is null
                sLogUtility.warn(DeviceManagerServiceLogIds.FORCE_CAP_UPDATE_TIMER_TASK_SET_DELETE_DEVICE_NULL);
            }
        }

        /**
         * @brief Check for BluetoothDevice to delete. Cancel timer after execution
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM ForceCapUpdateTask.run");
            sLogUtility.info(DeviceManagerServiceLogIds.FORCE_CAP_UPDATE_TIMER_TASK_RUN, mDeviceId);
            if (mDeviceToDelete != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.FORCE_CAP_UPDATE_TIMER_TASK_RUN_DELETE,
                        mDeviceToDelete.getAddress());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM ForceCapUpdateTask.run delete "
                        + mDeviceToDelete.getAddress());
                mConnectionPolicyManager.deleteDevice(mDeviceToDelete);
                // clear device to delete.
                mDeviceToDelete = null;
            } else {
                // No device set to delete. Ignore timer.
                sLogUtility.info(DeviceManagerServiceLogIds.FORCE_CAP_UPDATE_TIMER_TASK_RUN_NO_DELETE);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM ForceCapUpdateTask.run no delete");
            }
            // Set task to null so that it wont be executed while clearing.
            mForceCapUpdateTask = null;
            runAndCancelForceCapUpdateTimer();
        }

    }

    /**
     * @brief Set force cap update device id
     * @param deviceId : DeviceId of a device
     */
    public void setForceCapUpdatingDevice(int deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds.CM_SET_FORCE_CAP_UPDATING_DEVICE, deviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM setForceCapUpdatingDevice=" + deviceId);
        if (deviceId != DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID && mForceCapUpdateTimer == null) {
            // Start timer force cap update process
            mForceCapUpdateTask = new ForceCapUpdateTask(deviceId);
            mForceCapUpdateTimer = new Timer();
            long delay = DeviceServiceConstants.DELAY_100_SECOND;
            mForceCapUpdateTimer.schedule(mForceCapUpdateTask, delay);
            sLogUtility.info(DeviceManagerServiceLogIds.CM_SET_FORCE_CAP_UPDATING_DEVICE_TIMER_STARTED, delay + "");
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM setForceCapUpdatingDevice timer "
                    + "started " + delay);
        } else {
            // Do not start timer.
        }
    }

    /**
     * @brief Checks the force cap updating timer status
     * @param deviceId : DeviceId if a device
     * @return boolean : true if force cap update is ongoing
     */
    public boolean isForceCapUpdating(int deviceId) {
        boolean isForceCapUpdating = mForceCapUpdateTimer != null
                && mForceCapUpdateTask != null
                && mForceCapUpdateTask.getDeviceId() != DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID
                && mForceCapUpdateTask.getDeviceId() == deviceId;
        sLogUtility.info(DeviceManagerServiceLogIds.CM_IS_FORCE_CAP_UPDATING, new Integer[]{
            isForceCapUpdating ? DeviceServiceConstants.INTEGER_TRUE : DeviceServiceConstants.INTEGER_FALSE,
            deviceId});
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DM:DVM isForceCapUpdating deviceId=" + deviceId
                + ", isForceCapUpdating=" + isForceCapUpdating);
        return isForceCapUpdating;
    }

    /**
     * @brief Checks if a device is enabled for the given profile. Returns true if connected device is a new device
     * @param deviceId : Device ID
     * @param profile : Profile for projection
     * @return true if projection is enabled for the device or if the connected device is a new device
     */
    private boolean isProjectionEnabledOrNew(int deviceId, int profile) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + "]");
        boolean isProjectionEnabledOrNew = true;
        if (profile != DeviceConstants.DEFAULT_PROFILE_TYPE) {
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceId);
            if (deviceData != null) {
                HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
                isProjectionEnabledOrNew = profileEnableStatus.get(profile);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_DEVICE_DATA_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_IPEON_DEVICE_DATA_NULL);
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionEnabledOrNew = ["
                    + isProjectionEnabledOrNew + "]");
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profile is " + profile);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_IS_PROJECTION_ENABLED_PROFILE,
                    profile);
        }

        TraceLog.exitLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_IS_PROJECTION_ENABLED_USB_DEVICE_ID,
                new Integer[]{deviceId, isProjectionEnabledOrNew ? 1 : 0});
        return isProjectionEnabledOrNew;
    }

    /**
     * @brief Method to request projection for a device
     * @param deviceInformation : DeviceData for requesting projection
     */
    public void requestProjectionDirectly(DeviceInformation deviceInformation) {
        TraceLog.entryLog();

        if (deviceInformation != null) {
            int connectionManagerDevId = deviceInformation.getId();
            String portType = getDevicePortType(connectionManagerDevId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_INFO
                    + connectionManagerDevId + "portType " + portType);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_REQUEST_PROJECTION_DIRECTLY,
                    new Integer[]{connectionManagerDevId});
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(connectionManagerDevId);
            boolean chargeonlyMode = false;
            if (deviceData != null) {
                chargeonlyMode = deviceData.getChargeOnlyMode();
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "chargeonlymode = " + chargeonlyMode);
            if (!chargeonlyMode) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_INFO
                        + connectionManagerDevId);
                Set<String> capabilities = deviceInformation.getCapabilities();
                if (capabilities != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION_CAPABILITIES,
                            capabilities.toString());
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_PORT_TYPE, portType);
                    // If port type is REAR/UNKNOWN carplay projection is not requested
                    if (capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                            && !DeviceServiceConstants.USB_TYPE_REAR.equals(portType)
                            && !DeviceServiceConstants.USB_TYPE_UNKNOWN.equals(portType)) {
                        handleProjectionStart(DeviceConstants.PROFILE_CAR_PLAY, deviceInformation, false);
                    } else if (capabilities.contains(DeviceServiceConstants.Capability.IPOD)) {
                        //handled projection for Ipod.
                        requestProjectionForIpod(connectionManagerDevId);
                    } else {
                        //do nothing.
                    }
                    if (capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)) {
                        handleProjectionStart(DeviceConstants.PROFILE_ANDROID_AUTO, deviceInformation, false);
                    }
                    if (capabilities.contains(DeviceServiceConstants.Capability.MTP)
                            && !capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)) {
                        requestProjectionForMtp(connectionManagerDevId);
                    }
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION_CAPABLITIES_IS_NULL,
                            "ConnectionManager >>requestProjectionDirectly >>capabilities is null");
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_INFO
                        + deviceInformation + " Device in charge only mode");
                sLogUtility.warn(DeviceManagerServiceLogIds.CONNECTION_MANAGER_REQUEST_PROJECTION_DIRECTLY_CHARGE_ONLY);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceInformation is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_RPD_DEVICE_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to request projection for Ipod
     * @param deviceId : Device Id.
     */
    public void requestProjectionForMtp(int deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_CONNECTION_MANAGER_CHECK_FOR_MTP_DEVICE_ID,
                "requestProjectionForMtp deviceId = " + deviceId);
        DeviceInformation deviceInfo = getDeviceInfo(deviceId);
        if (deviceInfo != null) {
            List<DeviceInformation> activeProjectionList = getActiveProjectionList();
            if (!isProjectionRequestOngoing(deviceId)
                    && (activeProjectionList != null && !checkContains(deviceInfo, activeProjectionList))) {
                //Projection not active on same device
                HashMap<String, Integer> hashMap = new HashMap<>();
                hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData
                        .CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_MTP, deviceId);
                mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                        DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_MTP, hashMap));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Check for ipod capability and checks if projection for ipod has already been requested. If not, then
     *        projection for ipod will be requested.
     * @param deviceInformation : {@link DeviceInformation} of connected device
     */
    private void checkForIpod(DeviceInformation deviceInformation) {
        TraceLog.entryLog();
        if (deviceInformation != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceInformation = ["
                    + deviceInformation.getId() + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_CHECK_FOR_IPOD_DEVICE_ID,
                    deviceInformation.getId(), CM_DEVICE_INFO + deviceInformation.getId());
            int deviceId = deviceInformation.getId();
            Set<String> capabilities = deviceInformation.getCapabilities();
            if (capabilities != null) {
                if (capabilities.contains(DeviceServiceConstants.Capability.IPOD)) {
                    requestProjectionForIpod(deviceId);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device have IPod capability");
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device have no IPod capability");
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "capabilities = " + capabilities);
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_CFI_CAPABILITIES_NULL);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_CFI_DEVICE_INFORMATION_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles the starting of projection based on projection settings.
     * @param profile : Profile to start projection
     * @param deviceInfo : {@link DeviceInformation} of projection device
     */
    public void handleProjectionStart(int profile, DeviceInformation deviceInfo, boolean isFromQueue) {
        TraceLog.entryLog();
        boolean isProjectionRequested = false;
        if (deviceInfo != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_PROFILE + profile
                    + "], deviceInfo.id = [" + deviceInfo.getId() + "], isFromQueue = [" + isFromQueue + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_PROJECTION_PROFILE,
                    profile, CM_PROFILE + profile + "]");
            int deviceId = deviceInfo.getId();
            boolean isOnlyMtpSupported = checkIfMtpCapabilitiesOnly(deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_PROJECTION_PROFILE,
                    new Integer[]{profile, deviceId, isFromQueue ? 1 : 0});
            // CACAQ-15740 : If Wifi_AA request is from MD then process projection request
            if (isProjectionEnabledOrNew(deviceId, profile) || isWiredProjection(deviceInfo)
                    || mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()) {
                List<DeviceInformation> activeProjectionList = getActiveProjectionList();
                if (activeProjectionList == null || activeProjectionList.isEmpty()) {
                    // projection is not active
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection is not active");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_PROJECTION_NOT_ACTIVE,
                            new Integer[]{profile, deviceId});
                    isProjectionRequested = projectionRequestAfterCheckActiveCallStatus(deviceId, profile, isFromQueue);
                } else {
                    if (checkContains(deviceInfo, activeProjectionList)) {
                        // projection active on same device
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection active on same device. "
                                + "do nothing");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_CONNECTION_MANAGER_PROJECTION_ACTIVE_ON_SAME_DEVICE,
                                new Integer[]{profile, deviceId});
                    } else {
                        // projection active on another device
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection active on another device."
                                + " show popup");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_CONNECTION_MANAGER_PROJECTION_ACTIVE_ON_ANOTHER_DEVICE,
                                new Integer[]{profile, deviceId});
                        String portType = getDevicePortType(deviceId);
                        boolean isIPod = checkIPodCapabilities(deviceId);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "portType = ["
                                + portType + "], isIPod = [" + isIPod + "]");
                        if (isIPod && (DeviceServiceConstants.USB_TYPE_REAR.equals(portType)
                                || DeviceServiceConstants.USB_TYPE_UNKNOWN.equals(portType))) {
                            checkForIpod(deviceInfo);
                        } else if (isOnlyMtpSupported) {
                            requestProjectionForMtp(deviceId);
                        } else {
                            if (profile != DeviceConstants.PROFILE_IPOD
                                    && profile != DeviceConstants.PROFILE_MTP) {
                                // wired operation will not be from queue. In this case
                                // popup need to show.
                                if (!isFromQueue) {
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "projection switch notification"
                                                    + " profile=" + profile + ", device=" + deviceId);
                                    sLogUtility.info(DeviceManagerServiceLogIds.CM_SWITCH_NOTIFICATION_TRIGGERED,
                                            new Integer[]{profile, deviceId});
                                    prepareProjectionSwitchNotificationPopup(deviceId, profile);
                                } else if (!mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()) {
                                    isProjectionRequested = requestProjection(deviceId, profile,
                                            DeviceConstants.ConnectionState.CONNECTED, null);
                                } else {
                                    // Do nothing
                                }
                            } else {
                                if (profile == DeviceConstants.PROFILE_IPOD) {
                                    checkForIpod(deviceInfo);
                                } else if (profile == DeviceConstants.PROFILE_MTP) {
                                    requestProjectionForMtp(deviceId);
                                } else {
                                    // Do Nothing
                                }
                            }
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection disabled for profile=" + profile);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_PROJECTION_START_PROJECTION_DISABLED,
                        new Integer[]{profile, deviceId});
                checkForIpod(deviceInfo);
                if (isMtpSupported(deviceId)) {
                    requestProjectionForMtp(deviceId);
                }
            }
            // to clear the connection progress value.
            if (!isProjectionRequested && isFromQueue) {
                String btAddress = getBluetoothAddress(deviceInfo);
                mConnectionPolicyManager.clearConnectionProgressValue(btAddress, deviceInfo.getId());
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_DEV_INFO_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_HPS_DEVICE_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks whether projection request is for wired carplay or android auto
     * @param deviceInformation : Instance of {@link DeviceInformation}
     * @return true if device is USB connected and supports wired CP
     */
    private boolean isWiredProjection(DeviceInformation deviceInformation) {
        TraceLog.entryLog();
        boolean isWiredProjection = false;
        if (deviceInformation != null && deviceInformation.getCapabilities() != null) {
            int connectionType = getConnectionType(deviceInformation);
            Set<String> capabilities = deviceInformation.getCapabilities();
            isWiredProjection = (connectionType == DeviceServiceConstants.ConnectionType.USB)
                    && (capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)
                    || capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO));
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isWiredProjection = [" + isWiredProjection + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_IS_WIRED_PROJECTION, isWiredProjection);
        TraceLog.exitLog();
        return isWiredProjection;
    }

    /**
     * @brief Handles cancel projection request.
     * @param profile : Profile
     * @param deviceId : Device ID of projection device
     */
    public void cancelProjectionRequest(String profile, String deviceId) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projection canceled for profile=" + profile);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_CANCEL_PROJECTION_REQUEST, profile + "-" + deviceId);
        if (mCmsManager != null) {
            mCmsManager.cancelActivatingProjection();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_CANCEL_PROJECTION_CMSMANAGER_NULL_OBJECT,
                    "cancelProjectionRequest mCmsManager is null");
        }
    }

    /**
     * @brief Method used to check the Capabilities for Mtp
     * @param deviceId : Device Id.
     * @return boolean : Return the Mtp Capabilities status
     */
    private boolean checkIfMtpCapabilitiesOnly(int deviceId) {
        TraceLog.entryLog();
        boolean isMtpCapability = false;
        DeviceInformation deviceInformation = getDeviceInfo(deviceId);
        if (deviceInformation != null) {
            Set<String> capabilities = deviceInformation.getCapabilities();
            if (capabilities != null) {
                if (capabilities.contains(DeviceServiceConstants.Capability.MTP)
                        && !capabilities.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)
                        && !capabilities.contains(DeviceServiceConstants.Capability.CARLIFE)) {
                    isMtpCapability = true;
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.CM_CIMCO_CAPABILITY_NULL);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CAP_NULL);
                }
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_CIMCO_DEVICE_INFORMATION_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
        }
        TraceLog.exitLog();
        return isMtpCapability;
    }

    /**
     * @brief Method used to check the Capabilities for Mtp
     * @param deviceId : Device Id.
     * @return boolean : Return the Mtp Capabilities status
     */
    private boolean isMtpSupported(int deviceId) {
        TraceLog.entryLog();
        boolean isMtpCapability = false;
        DeviceInformation deviceInformation = getDeviceInfo(deviceId);
        if (deviceInformation != null) {
            Set<String> capabilities = deviceInformation.getCapabilities();
            if (capabilities != null) {
                if (capabilities.contains(DeviceServiceConstants.Capability.MTP)) {
                    isMtpCapability = true;
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.CM_IMS_CAPABILITY_NULL);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CAP_NULL);
                }
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_IMS_DEVICE_INFORMATION_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
        }
        TraceLog.exitLog();
        return isMtpCapability;
    }

    /**
     * @brief Checks if activeProjectionList contains deviceInfo
     * @param deviceInfo : DeviceInfo to check
     * @param activeProjectionList : Active device information list
     * @return true if list contains deviceInfo
     */
    private boolean checkContains(DeviceInformation deviceInfo, List<DeviceInformation> activeProjectionList) {
        TraceLog.entryLog();
        boolean contains = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_INFO + deviceInfo
                + "], activeProjectionList = [" + activeProjectionList + "]");
        for (DeviceInformation deviceInformation : activeProjectionList) {
            if (deviceInformation.getId() == deviceInfo.getId()) {
                contains = true;
                break;
            }
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "contains = " + contains);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_CONNECTION_MANAGER_CHECK_CONTAINS,
                contains, "contains = " + contains);
        return contains;
    }

    /**
     * @brief Get device name from CMS
     * @param connectionManagerId : ConnectionmanagerId of device
     * @return name of device from CMS
     */
    public String getCmsDeviceName(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        String deviceName = null;
        if (mCmsManager != null) {
            DeviceInformation deviceInfo = mCmsManager.getDeviceInformation(connectionManagerId);
            if (deviceInfo != null) {
                deviceName = deviceInfo.getName();
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_DEV_INFO_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceName = [" + deviceName + "]");
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Checks for active call status before invoking projection
     * @param deviceId : Device id
     * @param profile : Profile for projection
     * @return boolean : Status for request projection.
     */
    public boolean projectionRequestAfterCheckActiveCallStatus(int deviceId, int profile, boolean isFromQueue) {
        TraceLog.entryLog();
        boolean isProjectionRequested = false;
        CallData activeCallData = getActiveCall();
        if (activeCallData == null) {
            // no active call
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "no active call");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_NO_ACTIVE_CALL,
                    new Integer[]{deviceId, profile, isFromQueue ? 1 : 0});
            if (isFromQueue) {
                isProjectionRequested = requestProjection(deviceId, profile,
                        DeviceConstants.ConnectionState.CONNECTED, null);
            } else {
                mConnectionPolicyManager.clearQueueForWiredProjection();
                mConnectionManagerCallbacks.startProjectionWithId(deviceId, profile);
            }
        } else {
            // active call
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceId);
            if (deviceData != null) {
                if (activeCallData.getDeviceId() != null
                        && deviceData.getDeviceId() != null
                        && activeCallData.getDeviceId().equals(deviceData.getDeviceId())) {
                    // active call on same device
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "active call on same device");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_ACTIVE_CALL_ON_SAME_DEVICE,
                            new Integer[]{deviceId, profile, isFromQueue ? 1 : 0});
                    if (isFromQueue) {
                        isProjectionRequested = requestProjection(deviceId, profile,
                                DeviceConstants.ConnectionState.CONNECTED, null);
                    } else {
                        mConnectionManagerCallbacks.startProjectionWithId(deviceId, profile);
                    }
                } else {
                    // active call on another device
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "active call on another device");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_ACTIVE_CALL_ON_ANOTHER_DEVICE,
                            new Integer[]{deviceId, profile, isFromQueue ? 1 : 0});
                    // CACAQ-15740 : If active call on another device and wifi_AA projection
                    // request is from MD then show CallTransferPopup
                    if (isFromQueue
                            && !mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()) {
                        isProjectionRequested = requestProjection(deviceId, profile,
                                DeviceConstants.ConnectionState.CONNECTED, null);
                    } else {
                        // CACAQ-15740 : After showing Transfer call popup DM will request
                        // normal wifi_AA projection request. So reset the status of
                        // wifi_AA projection request from MD.
                        mConnectionPolicyManager.setWifiAaProjectionRequestFromMd(false);
                        prepareCallTransferPopup(deviceId, profile, activeCallData);
                    }
                }
            } else {
                // active call on some device. new device connected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "active call on some device. new device connected");
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_ACTIVE_CALL_ON_NEW_DEVICE,
                        new Integer[]{deviceId, profile, isFromQueue ? 1 : 0});
                if (isFromQueue) {
                    isProjectionRequested = requestProjection(deviceId, profile,
                            DeviceConstants.ConnectionState.CONNECTED, null);
                } else {
                    prepareCallTransferPopup(deviceId, profile, activeCallData);
                }
            }
        }
        TraceLog.exitLog();
        return isProjectionRequested;
    }

    /**
     * @brief Prepare popup for switching projection
     * @param profile : Profile type of projection
     * @param connectionManagerId : deviceid of connected device
     */
    private void prepareProjectionSwitchNotificationPopup(int connectionManagerId, int profile) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_PROFILE + profile + "], connectionManagerId = ["
                + connectionManagerId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_PROJECTION_PROFILE,
                new Integer[]{connectionManagerId, profile});
        DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(connectionManagerId);
        if (deviceData != null) {
            Intent intent = createExplicitIntent();
            intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                    DeviceConstants.PopupType.PROJECTION_SWITCH_NOTIFICATION);
            intent.putExtra(DeviceConstants.BUNDLE_PROFILE_TYPE, profile);
            intent.putExtra(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, connectionManagerId);
            intent.putExtra(DeviceConstants.BUNDLE_DEVICE_DATA, deviceData);
            intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
            mContext.sendBroadcast(intent, DeviceServiceConstants.BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "message or deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Prepare popup for transferring call and starting projection
     * @param profile : Profile type of projection
     * @param callData : {@link CallData} of active call
     */
    private void prepareCallTransferPopup(int connectionManagerId, int profile, CallData callData) {
        TraceLog.entryLog();
        if (mContext != null) {
            //Checking whether projection screen showing then send broadcast
            if (mConnectionPolicyManager.isProjectionScreenShowing()) {
                Intent dMmIntent = mConnectionPolicyManager.createExplicitIntentForDmm();
                mContext.sendBroadcast(dMmIntent, DeviceServiceConstants
                        .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
            }
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_TRANSFER_POPUP,
                    new Integer[]{connectionManagerId, profile});
            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO || profile == DeviceConstants.PROFILE_CAR_PLAY) {
                Intent intent = createExplicitIntent();
                intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                        DeviceConstants.PopupType.PROJECTION_START_AND_TRANSFER);
                intent.putExtra(DeviceConstants.BUNDLE_PROFILE_TYPE, profile);
                intent.putExtra(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, connectionManagerId);
                intent.putExtra(DeviceConstants.BUNDLE_CALL_DATA, callData);
                intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
                mContext.sendBroadcast(intent, DeviceServiceConstants
                        .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unhandled profile = " + profile);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Prepare popup for Projection not available
     * @param connectionManagerId : Connection manager Id.
     * @param profile : Profile type of projection
     */
    private void prepareProjectionUnavailablePopup(int connectionManagerId, int profile) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_UNAVAILABLE_POPUP,
                new Integer[]{connectionManagerId, profile});
        if (profile == DeviceConstants.PROFILE_ANDROID_AUTO || profile == DeviceConstants.PROFILE_CAR_PLAY) {
            Intent intent = createExplicitIntent();
            intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.PROJECTION_NOT_AVAILABLE);
            intent.putExtra(DeviceConstants.BUNDLE_PROFILE_TYPE, profile);
            intent.putExtra(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, connectionManagerId);
            intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
            mContext.sendBroadcast(intent, DeviceServiceConstants
                    .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unhandled profile = " + profile);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sends broadcast notifying HMI about USB detach event
     * @param deviceId : deviceId of detached device
     */
    private void sendUsbDetachEventToPopup(int deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_USB_DETACH_POPUP, deviceId);
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.USB_DETACH);
        intent.putExtra(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, deviceId);
        intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     */
    private Intent createExplicitIntent() {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                DeviceServiceConstants.DEFAULT_INDEX_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != DeviceServiceConstants.INDEX_ONE) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_NO_RCVR_FOUND);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_NO_RCEIVERS_FOUND,
                    CM_NO_RCVR_FOUND, CM_NO_RCVR_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
            }
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief Function used to get Active phone.
     * @return String : Device Address.
     */
    public CallData getActiveCall() {
        TraceLog.entryLog();
        CallData activeCallData = null;

        List<CallData> callDataList = mConnectionManagerCallbacks.getCurrentCallList();
        if (callDataList != null && callDataList.size() > PhoneConstants.DEFAULT_INDEX_ZERO) {
            for (CallData callData : callDataList) {
                int status = callData.getCallStatus();
                if (status == CallData.CALL_STATE_DIALING) {
                    activeCallData = callData;
                    break;
                }
            }
            if (activeCallData == null) {
                for (CallData callData : callDataList) {
                    int status = callData.getCallStatus();
                    if (status == CallData.CALL_STATE_ACTIVE
                            || status == CallData.CALL_STATE_HOLD) {
                        activeCallData = callData;
                        break;
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "callDataList : " + callDataList);
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_CALL_DATA_LIST_SIZE,
                    0, "callDataList is null");
        }

        if (activeCallData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Call available device  : "
                    + activeCallData.getDeviceId());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_CALL_AVAILABLE_DEVICE,
                    activeCallData.getDeviceId(), "Call available device  : "
                            + activeCallData.getDeviceId());
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GAC_ACTIVE_CALL_DATA_NULL);
        }

        TraceLog.exitLog();
        return activeCallData;
    }

    /**
     * @brief Method to check capabilities from CMS
     * @param deviceId : DeviceId of device
     * @param status : Status
     * @param shouldContinuePairing : true if pairing can be continued
     * @return
     */
    private boolean getCapabilitiesFromCms(int deviceId, int status, boolean shouldContinuePairing) {
        if (mCmsManager != null) {
            DeviceInformation deviceInformation = mCmsManager.getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                Set<String> capabilities = deviceInformation.getCapabilities();
                if (status == DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                    if (capabilities != null && !capabilities.isEmpty()) {
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_CONNECTION_MANAGER_CAPABALITIES_FROM_CMS,
                                capabilities.toString());
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CAPABILITIES + capabilities + "]");
                        if (capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)
                                || capabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {
                            shouldContinuePairing = false;
                            // Regarding CACDF-18033
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "no wireless capability found");
                        }
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "capabilities is null or empty");
                    }
                } else if (status == DeviceServiceConstants.INDEX_ONE) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "capabilities not updated");
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "invalid status = [" + status + "]");
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_GCFC_DEVICE_INFORMATION_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GCFC_MCONNECTION_MANAGER_NULL);
        }
        return shouldContinuePairing;
    }

    /**
     * @brief Method to update device name of device
     * @param deviceInfo : Instance of {@link DeviceInformation}
     */
    private void updateDeviceName(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_INFO + deviceInfo + "]");
        if (deviceInfo != null) {
            String deviceName = deviceInfo.getName();
            if (deviceName != null && !deviceName.isEmpty()) {
                mConnectionManagerCallbacks.updateDeviceName(deviceInfo);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceName is null or empty");
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_UDN_DEVICE_NAME_NULL_OR_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_DEV_INFO_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_UDN_DEVICE_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get connection progress value.
     * @return String :  current processing item
     */
    public String getConnectionProgress() {
        return mConnectionPolicyManager.getConnectionProgress();
    }

    /**
     * @brief Get the connection profile name.
     * @return String :  Profile name
     */
    public String getConnectionProfileName(String value) {
        return mConnectionPolicyManager.getConnectionProfileName(value);
    }

    /**
     * @brief Get the active projection profile.
     * @return int : Active projection profile
     */
    public int getActiveProjectionProfile() {
        return mConnectionPolicyManager.getActiveProjectionProfile();
    }

    /**
     * @brief Checks if projection request is ongoing for device
     * @param connectionManagerId : Connection manager of device
     * @return true if projection request is ongoing for device
     */
    public boolean isProjectionRequestOngoing(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        boolean isProjectionRequestOngoing = false;
        if (mProjectionRequestOngoingDevices.contains(connectionManagerId)) {
            isProjectionRequestOngoing = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionRequestOngoing = ["
                + isProjectionRequestOngoing + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_MANAGER_CHECK_IS_PROJECTION_REQUEST_ONGOING, isProjectionRequestOngoing);
        TraceLog.exitLog();
        return isProjectionRequestOngoing;
    }

    /**
     * @brief Checks if projection request is ongoing for any other device.
     * @param connectionManagerId : Connection manager of device
     * @return true if projection request is ongoing for any other device
     */
    public boolean isProjectionRequestOngoingAnyOtherDevice(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_MANGER_IS_REQUEST_CONN_MANAGER_ID, connectionManagerId);
        boolean isProjectionRequestOngoingOnAnyOtherDevice = false;
        ArrayList<Integer> projectionRequestOngoingDevices = new ArrayList<>(
                mProjectionRequestOngoingDevices);
        if (!projectionRequestOngoingDevices.isEmpty()) {
            if (projectionRequestOngoingDevices.contains(connectionManagerId)) {
                //fix for the crash in CACDF-22777
                projectionRequestOngoingDevices.remove(Integer.valueOf(connectionManagerId));
            }
            if (!projectionRequestOngoingDevices.isEmpty()) {
                isProjectionRequestOngoingOnAnyOtherDevice = true;
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionRequestOngoing = ["
                + isProjectionRequestOngoingOnAnyOtherDevice + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_MANGER_IS_REQUEST_ONGOING_ON_OTHER_DEVICE, isProjectionRequestOngoingOnAnyOtherDevice);
        TraceLog.exitLog();
        return isProjectionRequestOngoingOnAnyOtherDevice;
    }

    /**
     * @brief Checks if there is new capability in the device
     * @param deviceInfo : Instance of {@link DeviceInformation}
     * @param connectionType : Device connection type
     * @return true of new capability is found
     */
    private boolean isNewCapabilityFoundOrNewDevice(DeviceInformation deviceInfo, int connectionType) {
        TraceLog.entryLog();
        boolean newCapFound = true;
        if (deviceInfo != null && mConnectionManagerCallbacks != null) {
            Set<String> cmsCapabilities = deviceInfo.getCapabilities();
            int connectionManagerId = deviceInfo.getId();
            sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_ID,
                    connectionManagerId);
            sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_TYPE,
                    connectionType);
            sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_CAPABLITIES,
                    CM_DEV_INFO_GET_CAPABILITY + cmsCapabilities + "]");
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(connectionManagerId);
            if (deviceData != null) {
                String projectionCapabilities = deviceData.getProjectionCapabilities();
                if (projectionCapabilities != null && !projectionCapabilities.isEmpty()) {
                    List<String> projectionCapabilitiesList = new ArrayList<>(Arrays.asList(projectionCapabilities
                            .split(DeviceServiceConstants.SEMI_COLON)));
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "projectionCapabilitiesList from DM DB:"
                            + projectionCapabilitiesList);
                    if (!projectionCapabilitiesList.isEmpty()) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                CM_DEV_INFO_GET_CAPABILITY + cmsCapabilities + "]");
                        if (cmsCapabilities != null) {
                            newCapFound = false;
                            for (String capability : cmsCapabilities) {
                                if (!projectionCapabilitiesList.contains(capability)) {
                                    newCapFound = true;
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "new capability = " + capability);
                                    sLogUtility.info(
                                            DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_NEW_CAPABLITIES,
                                            capability);
                                    break;
                                }
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "cmsCapabilities is null");
                            sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_CMS_CAP_NULL,
                                    "cmsCapabilities is null");
                        }
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ProjectionCapabilities list is empty");
                        sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_PROJ_LIST_EMPTY,
                                "ProjectionCapabilities list is empty");
                    }

                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "projectionCapabilities is null");
                    sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_PROJ_CAP_NULL,
                            "projectionCapabilities is null");
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_DEVICE_DATA_NULL);
                sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_DEVICE_DATA_NULL,
                        CM_DEVICE_DATA_NULL);
            }
            // Projection capabilities will be updated when a new device or new capability is notified from CMS
            if (newCapFound) {
                mConnectionManagerCallbacks.updateProjectionCapabilities(deviceData, cmsCapabilities, connectionType);
                sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_NEW_CAP_FOUND,
                        "Device have new cmsCapabilities."
                                + " Update device cmsCapabilities");
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device have new cmsCapabilities."
                        + " Update device cmsCapabilities");
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceinfo or mConnectionManagerCallbacks is null");
            sLogUtility.info(DeviceManagerServiceLogIds.CM_NEW_CAPABILITY_OR_NEW_DEVICE_DEV_INFO_NULL,
                    "deviceinfo or mConnectionManagerCallbacks is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "newCapFound = " + newCapFound);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_IS_NEW_CAP_FOUND_OR_NEW_DEVICE, newCapFound);
        TraceLog.exitLog();
        return newCapFound;
    }

    /**
     * @brief Notify CM if some device asks for pairing with passKey
     * @param btAddress : of device which asks for pairing
     * @param passKey : is key which is passed for pairing
     */
    public void notifyPairingRequest(String btAddress, String passKey) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "btAddress = [" + btAddress + "], passKey = ["
                + passKey + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_NOTIFY_PAIRING_REQUEST,
                btAddress, "passKey = " + passKey);
        if (mCmsManager != null && btAddress != null && passKey != null) {
            mCmsManager.notifyBluetoothPairingRequest(btAddress, passKey);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mCmsManager, btAddress or passKey "
                    + CM_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_NPR_MCMS_MANAGER_MAC_PASS_KEY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify Projection Mode Active Capabilities Changes.
     * @param connectionManagerId : Connection Manager Id of device
     * @param status : Connection status
     * @param type : Projection type
     */
    public void notifyActiveProjectionModeCapabilitiesChanged(int connectionManagerId, int status, String type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        if (mCmsManager != null) {
            DeviceInformation deviceInfo = mCmsManager.getDeviceInformation(connectionManagerId);
            if (deviceInfo != null) {
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_CON_MGR_NOTIF_ACT_PRJ_MODE_CAP_CHANGED_DEVICE_ID,
                        deviceInfo.getId(),
                        "DeviceManagerSRVC ConnectionManager notifyActiveProjectionModeCapabilitiesChanged devId : "
                                + deviceInfo.getId());
                Set<String> activeCapabilities = deviceInfo.getActiveCapabilities();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "activeCapabilities = ["
                        + activeCapabilities + "]");
                if (activeCapabilities != null && mConnectionManagerCallbacks != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CON_MGR_NOTIF_ACT_PRJ_MODE_CAP_CHANGED_ACT_CPB,
                            activeCapabilities.toString(),
                            "DeviceMgrSRVC ConnectionManager notifyActiveProjectionModeCapabilitiesChanged actCapbty: "
                                    + activeCapabilities.toString());
                    mConnectionManagerCallbacks.onProjectionModeActiveCapabilitiesChanged(
                            connectionManagerId, activeCapabilities, status,
                            deviceInfo.getLastActiveCapability(), type);
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "activeCapabilities is null "
                            + "or mConnectionManagerCallbacks is null");
                    sLogUtility.warn(DeviceManagerServiceLogIds.CM_NAPMCC_ACTV_CAPABILITIES_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFO_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_NAPMCC_DEVICE_INFO_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_NAPMCC_MCMS_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for add connected device information to database
     * @param deviceInformation : Instance of deviceInformation
     */
    public void addDeviceInfoToDb(DeviceInformation deviceInformation) {
        TraceLog.entryLog();
        handleAddDeviceInfoToDb(deviceInformation);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to request projection for Ipod
     * @param deviceId : Device Id.
     */
    public void requestProjectionForIpod(int deviceId) {
        TraceLog.entryLog();
        DeviceInformation deviceInfo = getDeviceInfo(deviceId);
        if (deviceInfo != null) {
            List<DeviceInformation> activeProjectionList = getActiveProjectionList();
            if (!isProjectionRequestOngoing(deviceId)
                    && (activeProjectionList != null && !checkContains(deviceInfo, activeProjectionList))) {
                //Projection not active on same device
                HashMap<String, Integer> hashMap = new HashMap<>();
                hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData
                        .CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_IPOD, deviceId);
                mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                        DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_IPOD, hashMap));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Wrapper method for calling request projection to CM
     * @param connectionManagerId : Connection manager id of device
     * @param operation : Operation of Projection
     * @param callback : Callback to notify about request status
     */
    private void requestProjectionWrapper(int connectionManagerId, int operation,
                                          IConnectionManagementServiceCallback callback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + CM_OPERATION + operation + "]");
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setRequestProjectionWraper(connectionManagerId, operation, callback);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData
                .CONNECTION_MANAGER_REQUEST_PROJECTION_WRAPPER, deviceManagerData);
        mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_WRAPPER, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the connection manager handler.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyHandler(int type, HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type + ", "
                    + "hashmap = " + hashMap.toString());
            sLogUtility.info(
                    DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_HANDLER_NOTIFY_TYPE,
                    type);
            switch (type) {
                case DeviceServiceConstants.ConnectionManagerHandlerCallback.ADD_DEVICE_INFO_TO_DB:
                    DeviceInformation deviceInformation = (DeviceInformation) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CONNECTION_MANAGER_ADD_DEVICE_INFO_TO_DB);
                    handleAddDeviceInfoToDb(deviceInformation);
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_IPOD:
                    Integer deviceId = (Integer) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_IPOD);
                    handleRequestProjectionForIpod(deviceId);
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_MTP:
                    Integer deviceIdForMtp = (Integer) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_MTP);
                    handleRequestProjectionMtp(deviceIdForMtp);
                    break;

                case DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_WRAPPER:
                    DeviceManagerData deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CONNECTION_MANAGER_REQUEST_PROJECTION_WRAPPER);
                    handleRequestProjectionWrapper(deviceManagerData.getConnectionManagerDevId(),
                            deviceManagerData.getProjectionOperation(),
                            deviceManagerData.getProjectionCallback());
                    break;

                default:
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_HANDLER_NOTIFY_INVALID_TYPE,
                            type, CM_INVALID_TYPE + type);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            CM_INVALID_TYPE + type);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "hashMap value is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_NH_HASHMAP_VALUE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to request projection for Ipod
     * @param connectionManagerId : Device Id.
     */
    private void handleRequestProjectionMtp(int connectionManagerId) {
        TraceLog.entryLog();
        int operation = DeviceServiceConstants.RequestAction.EV_START_MTP_FORCE;
        IConnectionManagementServiceCallback callBack = new ConnectionManagerServiceCallback(
                connectionManagerId, operation);
        if (mCmsManager != null) {
            mCmsManager.requestProjection(connectionManagerId, operation, callBack);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "requestProjection called"
                    + " with connectionManagerId = [" + connectionManagerId + CM_OPERATION + operation + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION,
                    new Integer[]{connectionManagerId, operation});
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for add connected device information to database
     * @param deviceInformation : Instance of deviceInformation
     */
    private void handleAddDeviceInfoToDb(DeviceInformation deviceInformation) {
        TraceLog.entryLog();
        if (deviceInformation != null) {
            String macAddress = getDeviceInfoKey(deviceInformation);
            Set<String> capabilities = deviceInformation.getCapabilities();
            int connectionType = getConnectionType(deviceInformation);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "macAddress = " + macAddress + ", capabilities = "
                    + capabilities);
            int connectionManagerId = deviceInformation.getId();
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_ADD_DEVICE_TO_DB,
                    connectionManagerId, "macAddress = " + macAddress + ", capabilities = "
                            + capabilities);
            if (macAddress != null && !macAddress.isEmpty() && capabilities != null
                    && !capabilities.isEmpty() && mConnectionManagerCallbacks != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_ADD_DEVICE_INFO_TO_DB_MAC_ADDR,
                        macAddress,
                        "DeviceManagerSRVC ConnectionManager addDeviceInfoToDb macAddress: " + macAddress);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_ADD_DEVICE_INFO_TO_DB_CAPABILITES,
                        capabilities.toString(),
                        "DeviceManagerSRVC ConnectionManager addDeviceInfoToDb capabilities: "
                                + capabilities.toString());

                if (mConnectionManagerCallbacks.isDeviceInDb(connectionManagerId)) {
                    String btAddress = getBluetoothAddress(deviceInformation);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device found in db");
                    if (isNewCapabilityFoundOrNewDevice(deviceInformation, connectionType)) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "new capability found");
                    }
                    if (btAddress != null && !btAddress.isEmpty()) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "updating BluetoothAddress "
                                + btAddress + " for deviceId " + connectionManagerId);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_ADD_DEVICE_UPDATE_BT_ADDRESS,
                                connectionManagerId, "btAddress = " + btAddress);
                        mConnectionManagerCallbacks.updateBluetoothAddress(connectionManagerId, btAddress);
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "btAddress is null or empty");
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device not found in db. adding device");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_ADD_DEVICE_DEVICE_NEW,
                            connectionManagerId);
                    mConnectionManagerCallbacks.checkAndAddProjectionDeviceToDb(deviceInformation, macAddress,
                            connectionType, getCpProjectionRequestCalledMaxDevice());
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceInfo not added to db");
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_ADD_DEVICE_INFO_TO_DB_NOT_ADDED);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_HADITD_DEVICE_INFORMATION_NULL);
        }
        //This flag is used to identify CP projection requested during max device case and
        //it is set to false after setting it to device data.
        setCpProjectionRequestCalledMaxDevice(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to request projection for Ipod
     * @param connectionManagerId : Device Id.
     */
    public void handleRequestProjectionForIpod(int connectionManagerId) {
        TraceLog.entryLog();
        int operation = DeviceServiceConstants.RequestAction.EV_START_IPOD_FORCE;
        IConnectionManagementServiceCallback callBack = new ConnectionManagerServiceCallback(
                connectionManagerId, operation);
        if (mCmsManager != null) {
            mCmsManager.requestProjection(connectionManagerId, operation, callBack);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "requestProjection called"
                    + " with connectionManagerId = [" + connectionManagerId + CM_OPERATION + operation + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION,
                    new Integer[]{connectionManagerId, operation});
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Wrapper method for calling request projection to CM
     * @param connectionManagerId : Connection manager id of device
     * @param operation : Operation of Projection
     * @param callback : Callback to notify about request status
     */
    private void handleRequestProjectionWrapper(int connectionManagerId, int operation,
                                                IConnectionManagementServiceCallback callback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + CM_OPERATION + operation + "]");
        if (mCmsManager != null) {
            String portType = getDevicePortType(connectionManagerId);
            boolean isIPod = checkIPodCapabilities(connectionManagerId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "portType = ["
                    + portType + "], isIPod = [" + isIPod + "]");
            boolean isWired = isWiredOperation(operation);

            // CACSS-12771: Add additional parameters for wireless android auto connection
            if (operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO
                    || operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE
                    || operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_MD) {
                setRequestReason(connectionManagerId, false);
            }

            if (isWired && isIPod && (DeviceServiceConstants.USB_TYPE_REAR.equals(portType)
                    || DeviceServiceConstants.USB_TYPE_UNKNOWN.equals(portType))) {
                if (!isProjectionActiveForDevice(connectionManagerId)) {
                    handleRequestProjectionForIpod(connectionManagerId);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Already Projection Active for this device !!");
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CM_HANDLE_PROJECTION_ALREADY_ACTIVE_FOR_SAME_DEVICE);
                }
            } else {
                checkHfpDisconnectTimer(connectionManagerId, operation);
                if (operation == DeviceServiceConstants.RequestAction.EV_START_MTP_FORCE
                        || operation == DeviceServiceConstants.RequestAction.EV_STOP_MTP_FORCE) {
                    // Avoid updating Add Device button for MTP requests.
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "AddDevice button not "
                            + "updated for MTP requests.");
                } else {
                    // Update Add Device button for non MTP requests.
                    updateAddDeviceButtonState(operation, false);
                }

                int profileType = getProfileFromAction(operation);
                setProjectionRequestOngoingDevice(connectionManagerId, profileType);

                //CACDF-75744 : Projection connection status will be updated
                // after projection request.
                DeviceData deviceData = mConnectionPolicyManager
                        .getDeviceDataFromDevId(connectionManagerId);
                if (deviceData != null && operation != DeviceServiceConstants.RequestAction.EV_START_MTP_FORCE
                        && operation != DeviceServiceConstants.RequestAction.EV_START_IPOD_FORCE) {
                    if (isProjectionStopOperation(operation)) {
                        mConnectionPolicyManager.setConnectionStateAndNotify(profileType, deviceData,
                                DeviceConstants.ConnectionState.DISCONNECTING,
                                deviceData.getDeviceId());

                    } else {
                        // CACAQ-19008 : Show connecting text if projection request
                        // is not autoconnection, lastmode and AA from MD.
                        if (operation == DeviceServiceConstants.RequestAction.EV_START_CARPLAY_AUTO
                                || operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO
                                || operation == DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_AUTO
                                || operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO
                                || operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_MD) {
                            deviceData.setProfileConnectingTextShowStaus(profileType, false);
                        } else {
                            deviceData.setProfileConnectingTextShowStaus(profileType, true);
                        }
                        mConnectionPolicyManager.setConnectionStateAndNotify(profileType, deviceData,
                                DeviceConstants.ConnectionState.CONNECTING,
                                deviceData.getDeviceId());
                        // If deviceData.shouldLaunchProjection is true, then notify DMM to launch projection
                        checkShouldLaunchProjectionKey(connectionManagerId, deviceData);
                    }
                }

                // CACAQ-13571 : Check and send START_SWITCH_TO_CL intent to DMM
                // If DM requested to start CarLife profile when wired CP projection is active
                // then send START_SWITCH_TO_CL intent to DMM before DM requested to stop wired CP
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_CL_SWITCH_INTENT_SEND,
                        mIsStartSwitchToClIntentSend);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "handleRequestProjectionWrapper "
                        + "mIsStartSwitchToClIntentSend " + mIsStartSwitchToClIntentSend);
                if (operation == DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE
                        && mConnectionPolicyManager.getUserRequestedProjectionProfile()
                        == DeviceConstants.PROFILE_CAR_LIFE) {
                    mIsStartSwitchToClIntentSend = true;
                    mConnectionPolicyManager.sendSwitchIntentToDmm(
                            DeviceServiceConstants.INTENT_ACTION_START_SWITCH_TO_CL);
                } else if (operation == DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE
                            || operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE
                            || operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO) {
                    sendStopSwitchIntentToDmm();
                } else {
                    //Do nothing.
                }
                // If projection request is wifi_AA from MD then reset the
                // status before requesting projection
                if (mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()) {
                    mConnectionPolicyManager.setWifiAaProjectionRequestFromMd(false);
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "requestProjection called with "
                        + CM_DEVICE_ID + connectionManagerId + CM_OPERATION + operation + "]");
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION,
                        new Integer[]{connectionManagerId, operation});

                String connectionProgress = getConnectionProgress();
                sLogUtility.info(DeviceManagerServiceLogIds.CM_REQ_PROJECTION_CONNECTION_PROGRESS,
                        connectionProgress);
                boolean isProjectionAutoConnection = mConnectionPolicyManager
                        .getIsProjectionAutoConnection(connectionProgress);
                sLogUtility.info(DeviceManagerServiceLogIds.CM_REQ_PROJECTION_IS_PROJECTION_AUTOCONNECTION,
                        isProjectionAutoConnection);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "requestProjection connProgress: "
                        + connectionProgress + "isProjectionAutoConnection: " + isProjectionAutoConnection);
                String deviceId = null;
                if (deviceData != null) {
                    deviceId = deviceData.getDeviceId();
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds.CM_REQ_PROJECTION_DEV_DATA_NULL);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "requestProjection deviceData Null");
                }
                /*CACDF-148641 : Set the user-reauthenticate deviceId so as to ignore the BOND_NONE status
                from PF before PAIRING_REQUEST*/
                if (!isProjectionAutoConnection) {
                    mConnectionPolicyManager.setUserReauthenticateDevice(deviceId);
                }

                mCmsManager.requestProjection(connectionManagerId, operation, callback);
            }

        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set value of 'aapConnect' to true in DeviceInformation.ExtraData so that DMM can launch the projection
     *        when connected
     * @param connectionManagerId : CMS id of device
     * @param deviceData : Instance of DeviceData
     */
    private void checkShouldLaunchProjectionKey(int connectionManagerId, DeviceData deviceData) {
        // If deviceData.getShouldLaunchProjection() is true, then set CMS's ExtraData 'aapConnect'
        // to true
        if (deviceData != null && deviceData.getShouldLaunchProjection() && mCmsManager != null) {
            DeviceInformation deviceInformation = mCmsManager.getDeviceInformation(connectionManagerId);
            Map<String, String> extraData = deviceInformation.getExtraData();
            // Store the current value of 'aapConnect' locally for restoring after #requestProjection sequence
            if (extraData != null && extraData.containsKey(DeviceServiceConstants.KEY_AAP_CONNECT)) {
                mAapConnectValueBackup = extraData.get(DeviceServiceConstants.KEY_AAP_CONNECT);
            } else {
                // Ignore if value is not present
            }
            // reset shouldLaunchProjection in deviceData after use
            mConnectionPolicyManager.setShouldLaunchProjection(deviceData.getDeviceId(), false);
            // set extraData to CMS
            setExtraDataToCms(connectionManagerId, DeviceServiceConstants.KEY_AAP_CONNECT,
                    DeviceServiceConstants.VALUE_AAP_CONNECT);
        } else {
            // else do not set to cms
        }
    }

    /**
     * @brief Method used to update "add device" button state.
     * @param operation : Projection operation type
     * @param addDeviceButtonState : If button state is true then enable "Add device" button otherwise disable.
     */
    private void updateAddDeviceButtonState(int operation, boolean addDeviceButtonState) {
        boolean projectionStartOperation = isProjectionStartOperation(operation);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_UPDATE_ADD_DEVICE_BUTTON,
                addDeviceButtonState);
        //CACDF-90366 : Fix for add device button not disabled.
        if (mCmsManager != null && mConnectionManagerCallbacks != null
                && projectionStartOperation) {
            mConnectionManagerCallbacks.updateAddDeviceButtonState(addDeviceButtonState);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CMS_MGR_NULL
                    + "or isProjectionStartOperation is false or mConnectionManagerCallbacks is null ");
        }
    }

    /**
     * @brief Method used to check the Capabilities for IPod
     * @param deviceId : Device Id.
     * @return boolean : Return the IPod Capabilities status
     */
    public boolean checkIPodCapabilities(int deviceId) {
        TraceLog.entryLog();
        boolean isIPodCapability = false;
        DeviceInformation deviceInformation = getDeviceInfo(deviceId);
        if (deviceInformation != null) {
            Set<String> capabilities = deviceInformation.getCapabilities();
            if (capabilities != null) {
                if (capabilities.contains(DeviceServiceConstants.Capability.IPOD)) {
                    isIPodCapability = true;
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CAP_NULL);
                }
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
        }
        TraceLog.exitLog();
        return isIPodCapability;
    }

    /**
     * @brief Method to get connectiontype from device Id
     * @param deviceId : Connection manager dev id of the device
     * @return deviceConnectionType : Connection type of device. Values include DeviceConstants.ConnectionType.USB,
     *         DeviceConstants.ConnectionType.BLUETOOTH.
     */
    public int getConnectionTypeFromDeviceId(int deviceId) {
        TraceLog.entryLog();
        int connectionType = DeviceServiceConstants.ARRAY_INDEX_ZERO;
        if (mCmsManager != null) {
            DeviceInformation devInfo = mCmsManager
                    .getDeviceInformation(deviceId);
            connectionType = getConnectionType(devInfo);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    CM_CMS_MANAGER_NULL);
        }
        TraceLog.exitLog();
        return connectionType;
    }

    /**
     * @brief Method to check Connection Type of a device.
     * @param deviceInfo : Instance of DeviceInformation.
     * @return deviceConnectionType : Connection type of device. Values include DeviceConstants.ConnectionType.USB,
     *         DeviceConstants.ConnectionType.BLUETOOTH.
     */
    public int getConnectionType(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        int connectionType = DeviceServiceConstants.ConnectionType.INVALID;
        if (mCmsManager != null && deviceInfo != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceInfo.getId() + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CONN_TYPE_DEVICE_ID,
                    deviceInfo.getId(),
                    "DeviceManagerSRVC ConnectionManager getConnectionType deviceInfo deviceId : "
                            + deviceInfo.getId());
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceInfo.getId());
            if (isUsbConnectedDevice(deviceInfo)) {
                connectionType = DeviceServiceConstants.ConnectionType.USB;
            } else if (deviceData != null && deviceData.getSupportingProfiles() != null
                    && deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_HFP)) {
                connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "invalid connection type");
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CONN_TYPE_INVALID_CONN_TYPE);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mCmsManager or deviceInfo is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GCT_MCMS_MANAGER_DEVICE_INFO_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connection type is " + connectionType);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CONN_TYPE,
                connectionType,
                "DeviceManagerSRVC ConnectionManager getConnectionType connectionType : " + connectionType);
        TraceLog.exitLog();
        return connectionType;
    }

    /**
     * @brief Method for get USB connected devices
     * @return List&lt;UsbDevice&gt; : Usb devices list.
     */
    public List<DeviceInformation> getUsbConnectedDevices() {
        TraceLog.entryLog();
        List<DeviceInformation> usbDevices = new ArrayList<>();
        if (mCmsManager != null) {
            DeviceQuery deviceQuery = new DeviceQuery()
                    .isConnected(DeviceServiceConstants.CmsConnectionMethodKey.CONN_USB);
            usbDevices = getDevicesByQuery(deviceQuery);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GUCD_MCMS_MANAGER_NULL);
        }

        TraceLog.exitLog();
        return usbDevices;
    }

    /**
     * @brief Method for get wireless devices.
     * @return List&lt;UsbDevice&gt; : Usb devices list.
     */
    public List<DeviceInformation> getWirelessDevices() {
        TraceLog.entryLog();
        List<DeviceInformation> wirelessDevices = new ArrayList<>();
        if (mCmsManager != null) {
            DeviceQuery deviceQuery = new DeviceQuery()
                    .isConnected(DeviceServiceConstants.CmsConnectionMethodKey.CONN_WIFI);
            wirelessDevices = getDevicesByQuery(deviceQuery);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "mConnectionManagementServiceManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GWD_MCONNECTION_MANAGEMENT_SRVC_MNGR_NULL);
        }
        TraceLog.exitLog();
        return wirelessDevices;
    }

    /**
     * @brief Method to get projection active wired device profile.
     * @return int : projection active profile.
     */
    private int getProjectionActiveWiredDeviceProfile(int deviceId) {
        TraceLog.entryLog();
        int profile = DeviceServiceConstants.INVALID_OPERATION;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getProjectionActiveWiredDeviceProfile deviceId" + deviceId);
        sLogUtility.warn(DeviceManagerServiceLogIds
                .CM_GET_PRJN_ACTV_WRD_CMS_MNGR_DEV_ID, deviceId);
        List<DeviceInformation> wiredDevices;
        if (mCmsManager != null) {
            DeviceQuery deviceQuery = createActiveCapabilityQuery(DeviceServiceConstants
                    .Capability.ANDROID_AUTO).or(createActiveCapabilityQuery(DeviceServiceConstants
                    .Capability.CARPLAY));
            wiredDevices = getDevicesByQuery(deviceQuery);
            if (wiredDevices != null) {
                for (DeviceInformation deviceInformation : wiredDevices) {
                    if (deviceInformation.getId() == deviceId) {
                        Set<String> capabilities = deviceInformation.getActiveCapabilities();
                        if (capabilities != null) {
                            if (capabilities.contains(DeviceServiceConstants.Capability.CARPLAY)) {
                                profile = DeviceConstants.PROFILE_CAR_PLAY;
                            } else if (capabilities.contains(DeviceServiceConstants.Capability
                                    .ANDROID_AUTO)) {
                                profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                            } else {
                                // do nothing
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                    "capabilities null");
                            sLogUtility.warn(DeviceManagerServiceLogIds
                                    .CM_GET_PRJN_ACTV_WRD_CMS_MNGR_NO_CAPABILITY);
                        }
                    }
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "mConnectionManagementServiceManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GET_PRJN_ACTV_WRD_CMS_MNGR_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getProjectionActiveWiredDeviceProfile profile" + profile);
        sLogUtility.warn(DeviceManagerServiceLogIds
                .CM_GET_PRJN_ACTV_WRD_CMS_MNGR_PROFILE, profile);
        TraceLog.exitLog();
        return profile;
    }

    /**
     * @brief Method used to check USB connected device or not.
     * @param deviceInfo : Instance of DeviceInformation.
     * @return isUsbConnectedDevice : Return true if device is connected via USB otherwise it false.
     */
    private boolean isUsbConnectedDevice(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        boolean isUsbConnectedDevice = false;
        if (deviceInfo != null && mCmsManager != null) {
            List<DeviceInformation> usbConnectedDevices = getUsbConnectedDevices();
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_IS_USB_CONNECTED_DEVICE_DEVICE_ID,
                    new Integer[]{deviceInfo.getId(), usbConnectedDevices.size()});
            for (DeviceInformation usbConnectedDevice : usbConnectedDevices) {
                if (usbConnectedDevice.getId() == deviceInfo.getId()) {
                    //Dont consider a device as usb if the port type is UNKNOWN and has carlife capability
                    if (((usbConnectedDevice.getCapabilities().contains(DeviceConstants.Capability.CARPLAY)
                            || usbConnectedDevice.getCapabilities().contains(DeviceConstants.Capability.WIFI_CARPLAY))
                            && (DeviceServiceConstants.USB_TYPE_REAR
                            .equals(getDevicePortType(usbConnectedDevice.getId()))
                            || DeviceServiceConstants.USB_TYPE_UNKNOWN
                            .equals(getDevicePortType(usbConnectedDevice.getId()))))
                            || (usbConnectedDevice.getCapabilities().contains(DeviceConstants.Capability.CARLIFE)
                            && (DeviceServiceConstants.USB_TYPE_UNKNOWN
                            .equals(getDevicePortType(usbConnectedDevice.getId()))))) {
                        isUsbConnectedDevice = false;
                    } else {
                        isUsbConnectedDevice = true;
                    }
                    break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceInfo or mCmsManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_IUCD_DEVICE_INFO_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CON_MGR_IS_USB_CONNECTED_DEVICE_STATUS, isUsbConnectedDevice);
        TraceLog.exitLog();
        return isUsbConnectedDevice;
    }

    /**
     * @brief Method for get InfoKey of device.
     * @param deviceInfo : Instance of DeviceInformation.
     * @return deviceInfoKey : Returns deviceInfoKey it contains USB_ID or BT_ADDRESS.
     */
    private String getDeviceInfoKey(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        String deviceInfoKey = DeviceServiceConstants.STRING_EMPTY;
        if (deviceInfo != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_INFO + deviceInfo.getId()
                    + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_DEVICE_INFO_KEY_DEVICE_ID,
                    deviceInfo.getId(),
                    "DeviceManagerSRVC ConnectionManager getDeviceInfoKey deviceId : "
                            + deviceInfo.getId());
            String deviceBtAddress = deviceInfo.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS);
            if (deviceBtAddress != null && !deviceBtAddress.isEmpty()) {
                deviceInfoKey = deviceBtAddress;
            } else {
                String usbId = deviceInfo.getExtraData(DeviceServiceConstants.DeviceInfo.USB_ID);
                if (usbId != null && !usbId.isEmpty()) {
                    deviceInfoKey = usbId;
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "UsbId : " + usbId);
                }
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceInfoKey=" + deviceInfoKey);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_DEVICE_INFO_KEY,
                    deviceInfoKey,
                    "DeviceManagerSRVC ConnectionManager getDeviceInfoKey deviceInfoKey : "
                            + deviceInfoKey);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_DEV_INFO_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GDIK_DEVICE_INFO_NULL);
        }
        TraceLog.exitLog();
        return deviceInfoKey;
    }

    /**
     * @brief Method to get Bluetooth Address of device.
     * @param deviceInfo : Instance of {@link DeviceInformation}
     * @return bluetoothAddress : Bluetooth Address if device
     */
    public String getBluetoothAddress(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        String bluetoothAddress = null;
        if (deviceInfo != null) {
            bluetoothAddress = deviceInfo.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceInfo.getId()
                    + "], bluetoothAddress = [" + bluetoothAddress + "]");
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_DEV_INFO_NULL);
        }
        TraceLog.exitLog();
        return bluetoothAddress;
    }

    /**
     * @brief Method used to get Device information.
     * @param deviceId : Device address.
     * @return deviceInformation : Instance of DeviceInformation.
     */
    @Nullable
    public DeviceInformation getDeviceInfo(int deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_DEVICE_INFO_ARG_DEVICE_ID,
                deviceId,
                "DeviceManagerSRVC ConnectionManager getDeviceInfo arg deviceId : " + deviceId);
        DeviceInformation deviceInformation = null;
        if (mCmsManager != null) {
            deviceInformation = mCmsManager.getDeviceInformation(deviceId);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GDI_MCMS_MANAGER_NULL);
        }
        return deviceInformation;
    }

    /**
     * @brief Method used to get Device information.
     * @param deviceId : Device address.
     * @return int : Return the Usb port number.
     */
    @Nullable
    public int getDevicePortNumber(int deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + "]");
        int portNumber = DeviceServiceConstants.UsbPortNumber.INVALID_PORT;
        if (mCmsManager != null) {
            DeviceInformation deviceInformation = mCmsManager.getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                try {
                    String extraData = deviceInformation.getExtraData(
                            DeviceServiceConstants.DeviceInfo.USB_HUB_PORT_NUMBER);
                    if (extraData != null) {
                        portNumber = Integer.parseInt(extraData);
                    }
                } catch (NumberFormatException numberFormatException) {
                    TraceLog.exceptionLog("invalid port Number", numberFormatException);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        DEVICE_INFORMATION_IS_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    CM_CMS_MANAGER_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "portNumber = " + portNumber);
        return portNumber;
    }

    /**
     * @brief Method used to get Device information.
     * @param deviceId : Device address.
     * @return String : Return the Usb port type.
     */
    public String getDevicePortType(int deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + "]");
        String portType = DeviceServiceConstants.USB_TYPE_INVALID;
        if (mCmsManager != null) {
            DeviceInformation deviceInformation = mCmsManager.getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                // USB_LOC is the new interface to get PortType
                // Expected values are FRONT, REAR, UNKNOWN.
                portType = deviceInformation.getExtraData(
                        DeviceServiceConstants.DeviceInfo.USB_HUB_PORT_TYPE);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "portType--: " + portType);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        DEVICE_INFORMATION_IS_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    CM_CMS_MANAGER_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_USB_PORT_TYPE,
                portType);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "portType = " + portType);
        return portType;
    }

    /**
     * @brief Method for remove device from Connection Manager device list.
     * @param connectionManagerId : removal device id.
     */
    public void removeDeviceFromConnectionManagerList(int connectionManagerId) {
        TraceLog.entryLog();
        if (mCmsManager != null) {
            boolean removeStatus = mCmsManager.removeDevice(connectionManagerId);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_REMOVE_DEVICE_FROM_CMS,
                    new Integer[]{connectionManagerId, removeStatus ? 1 : 0});
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "RemoveDeviceFromConnectionManagerList : " + removeStatus);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_RDFCML_MCMS_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Projection Start and Stop.
     * @param deviceId : Device Address.
     * @param profileType : Profile type of projection
     * @param profileStatus : Projection connection type.  Possible values are
     *                       DeviceConstants.ConnectionState.CONNECT,
     *                       DeviceConstants.ConnectionState.DISCONNECT.
     * @return boolean : Status for request projection.
     */
    public boolean requestProjection(int deviceId, int profileType, @DeviceConstants.ConnectionState int profileStatus,
                                     IConnectionManagementServiceCallback connectionManagementServiceCallback) {
        TraceLog.entryLog();
        boolean isProjectionRequested = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId
                + "], ProfileType = [" + profileType + "] profileStatus = " + profileStatus);

        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_REQUEST_PROJ_ARG_DEVICEID_PROFTYPE_PROFSTATUS,
                new Integer[]{deviceId, profileType, profileStatus},
                "DeviceManagerSRVC ConnectionManager requestProjection arg deviceId : "
                        + deviceId + ", profileType : " + profileType + ", profileStatus : " + profileStatus);
        if (mCmsManager != null) {
            DeviceInformation devInfo = mCmsManager
                    .getDeviceInformation(deviceId);
            if (devInfo != null) {
                int connectionType;
                if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    connectionType = getProjectionConnectionType(devInfo);
                } else {
                    connectionType = getConnectionType(devInfo);
                }
                int operation = getRequestProjectionType(profileType, profileStatus,
                        connectionType);
                if ((operation != DeviceServiceConstants.INVALID_OPERATION)
                        && checkDeviceHasCapability(deviceId, operation)
                        && ((isProjectionEnabledOrNew(deviceId, profileType) || isWiredProjection(devInfo))
                        || profileStatus == DeviceConstants.ConnectionState.DISCONNECTED
                        || isCarLifeCapabilityFound(devInfo)
                        || mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd())) {

                    TraceLog.log(DeviceServiceConstants.TAG, CM_DEV_HAS_CAP);
                    if (connectionManagementServiceCallback != null) {
                        requestProjectionWrapper(deviceId, operation,
                                connectionManagementServiceCallback);
                    } else {
                        requestProjectionWrapper(deviceId, operation,
                                new ConnectionManagerServiceCallback(deviceId, operation));
                    }

                    isProjectionRequested = true;
                } else {
                    TraceLog.log(DeviceServiceConstants.TAG, "device has no capability");
                    // If device has no capability when processing
                    // wifi_AA projection request from MD then reset the status
                    try {
                        sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_PROJECTION_ONFINISH);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_FINISH_MANUALLY);
                        TraceLog.log(DeviceServiceConstants.TAG, "Calling onFinish manually , null checking");
                        if (connectionManagementServiceCallback != null) {
                            TraceLog.log(DeviceServiceConstants.TAG, "connectionManagementServiceCallback "
                                    + "is not null");
                            connectionManagementServiceCallback.onFinish(Constants.FAILURE_STATUS);
                        } else if (mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()) {
                            IConnectionManagementServiceCallback callBack = new ConnectionManagerServiceCallback(
                                    deviceId, operation);
                            callBack.onFinish(Constants.FAILURE_STATUS);
                        } else {
                            //CACDF-125336 : For avoiding second time projection connection request.
                            IConnectionManagementServiceCallback callBack = new ConnectionManagerServiceCallback(
                                    deviceId, operation);
                            callBack.onFinish(Constants.FAILURE_STATUS);
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    CMSC_NULL);
                            sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_PROJECTION_CALL_BACK_NULL);
                        }

                    } catch (RemoteException e) {
                        TraceLog.exceptionLog("", e);
                    }
                    mConnectionPolicyManager.setWifiAaProjectionRequestFromMd(false);
                    isProjectionRequested = true;
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFO_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_RP_DEVINFO_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManagementService is "
                    + "null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_RP_MCMS_MANAGER_NULL);
        }
        //CACDF-30306 - If request projection is not triggered then connection progress value need
        // to be cleared.
        if (!isProjectionRequested) {
            sLogUtility.info(DeviceManagerServiceLogIds.CM_CLR_CONN_PROGRESS_TRIGGERED);
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceId);
            if (deviceData != null) {
                String devId = deviceData.getDeviceId();
                if (devId != null) {
                    //CACDF-30736- After clearing progress pending request not considered.
                    mConnectionPolicyManager.cancelTimer(deviceData, profileType);
                    mConnectionPolicyManager.clearConnectionProgressForDevice(deviceId);
                    mConnectionPolicyManager
                            .processPendingItemsIfAny(profileType,
                                    DeviceConstants.ConnectionState.DISCONNECTED, devId);
                }
            }
        }
        TraceLog.exitLog();
        return isProjectionRequested;
    }

    /**
     * @brief Method to get connection type of  device with active projection
     * @param deviceInfo : Device info.
     * @return int : Return projection connection type.
     */
    private int getProjectionConnectionType(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        TraceLog.log(DeviceServiceConstants.TAG, "deviceInfo - " + deviceInfo);
        int connectionType = DeviceServiceConstants.ConnectionType.INVALID;
        if (deviceInfo != null) {
            Map<String, Integer> capabilityStatus = deviceInfo.getCapabilityStatus();
            TraceLog.log(DeviceServiceConstants.TAG, "capabilityStatus - " + capabilityStatus);
            if (capabilityStatus != null) {
                for (Map.Entry<String, Integer> entry : capabilityStatus.entrySet()) {
                    if (entry != null) {
                        TraceLog.log(DeviceServiceConstants.TAG, "capabilityStatus value- " + entry.getValue()
                                + " key : " + entry.getKey());
                        if (entry.getValue().equals(DeviceServiceConstants.DeviceCapabilityState.ACTIVE)) {
                            String capability = entry.getKey();
                            if (capability != null) {
                                if (capability.equals(DeviceInformation.DeviceCapability
                                        .CAP_WIFI_CARPLAY)
                                        || capability.equals(DeviceInformation.DeviceCapability
                                        .CAP_WIFI_ANDROIDAUTO)
                                        || capability.equals(DeviceInformation.DeviceCapability
                                        .CAP_WIFI_CARLIFE)) {
                                    connectionType = DeviceServiceConstants.ConnectionType
                                            .BLUETOOTH;
                                } else if (capability.equals(DeviceInformation.DeviceCapability
                                        .CAP_CARPLAY)
                                        || capability.equals(DeviceInformation.DeviceCapability
                                        .CAP_ANDROIDAUTO)
                                        || capability.equals(DeviceInformation.DeviceCapability
                                        .CAP_CARLIFE)
                                        || capability.equals(DeviceInformation.DeviceCapability
                                        .CAP_USB_IPOD)
                                        || capability
                                        .equals(DeviceInformation.DeviceCapability
                                                .CAP_MTP)) {
                                    connectionType = DeviceServiceConstants.ConnectionType.USB;
                                } else {
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "No matching capability found");
                                    sLogUtility.info(DeviceManagerServiceLogIds.CMG_GET_PROFILE_CONN_TYPE_CAPABILITY,
                                            "No matching capability found");
                                }
                            } else {
                                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "key is null");
                            }

                            if (connectionType != DeviceServiceConstants.ConnectionType.INVALID) {
                                break;
                            }
                        }
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "capability entry is null");
                    }
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "capability status is null");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
        }
        TraceLog.exitLog();
        return connectionType;
    }

    /**
     * @brief Method to request projection by type
     * @param deviceId : Device Address.
     * @param operation : Operation for request projection
     * @param connectionManagementServiceCallback : IConnectionManagementServiceCallback instance
     */
    public void requestProjectionByType(int deviceId, int operation,
                                        IConnectionManagementServiceCallback connectionManagementServiceCallback) {
        TraceLog.entryLog();
        TraceLog.log(DeviceServiceConstants.TAG, "deviceId - " + deviceId + " operation" + operation);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_REQUEST_PROJECTION_BY_TYPE,
                new Integer[]{deviceId, operation});
        DeviceInformation devInfo = null;
        if (mCmsManager != null) {
            devInfo = mCmsManager.getDeviceInformation(deviceId);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mCmsManager is null");
        }
        if ((operation != DeviceServiceConstants.INVALID_OPERATION) && checkDeviceHasCapability(deviceId, operation)
                && (isProjectionStopOperation(operation) || isProjectionEnabledOrNew(deviceId,
                getProfileFromAction(operation)) || (devInfo != null && isCarLifeCapabilityFound(devInfo)))) {
            TraceLog.log(DeviceServiceConstants.TAG, CM_DEV_HAS_CAP);
            requestProjectionWrapper(deviceId, operation, connectionManagementServiceCallback);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_MANAGER_REQUEST_PROJECTION_BY_TYPE_NO_CAP_OR_DISABLED);
            TraceLog.log(DeviceServiceConstants.TAG, "device has no capability or is disabled");
            // CACAQ-13571 : Check and send STOP_SWITCH_TO_CL intent to DMM
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_MANAGER_REQUEST_PROJECTION_BY_TYPE_CL_SWITCH_INTENT_SEND,
                    mIsStartSwitchToClIntentSend);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "requestProjectionByType "
                    + "mIsStartSwitchToClIntentSend " + mIsStartSwitchToClIntentSend);
            if (operation == DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE) {
                sendStopSwitchIntentToDmm();
            }
            try {
                TraceLog.log(DeviceServiceConstants.TAG, CM_FINISH_MANUALLY);
                if (connectionManagementServiceCallback != null) {
                    connectionManagementServiceCallback.onFinish(Constants.FAILURE_STATUS);
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                            CMSC_NULL);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("", e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request projection for last mode wired without checking enable status
     * @param connectionManagerId : Device Address.
     * @param operation : Operation for request projection
     * @param callback : IConnectionManagementServiceCallback instance
     */
    public void requestProjectionIgnoreEnableStatus(int connectionManagerId, int operation,
                                                    IConnectionManagementServiceCallback callback) {
        TraceLog.entryLog();
        TraceLog.log(DeviceServiceConstants.TAG, CM_CONN_MGR_ID + connectionManagerId
                + CM_OPERATION + operation + "]");
        if (checkDeviceHasCapability(connectionManagerId, operation)) {
            TraceLog.log(DeviceServiceConstants.TAG, CM_DEV_HAS_CAP);
            requestProjectionWrapper(connectionManagerId, operation, callback);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_REQUEST_PROJECTION_IGNORE_ENABLE_STATUS_NO_CAP,
                    connectionManagerId);
            TraceLog.log(DeviceServiceConstants.TAG, "device has no capability or is disabled");
            try {
                TraceLog.log(DeviceServiceConstants.TAG, CM_FINISH_MANUALLY);
                if (callback != null) {
                    callback.onFinish(Constants.FAILURE_STATUS);
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                            CMSC_NULL);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("exception when calling onFinish", remoteException);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get projection operation type
     * @param profileType : Profile type.
     * @param profileStatus :  Projection profile status.  Possible values are
     *                       DeviceConstants.ConnectionState.CONNECT,
     *                       DeviceConstants.ConnectionState.DISCONNECT.
     * @param connectionType : Device connection type (USB/Bluetooth).
     * @return int : Operation type.
     */
    private int getRequestProjectionType(int profileType, @DeviceConstants.ConnectionState int profileStatus,
                                         int connectionType) {
        TraceLog.entryLog();
        int operation = DeviceServiceConstants.INVALID_OPERATION;
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_REQ_PROJ_TYPE_ARG_PROFILE_TYPE,
                profileType,
                "DeviceManagerSRVC ConnectionManager getRequestProjectionType called with profileType: "
                        + profileType);
        switch (profileType) {
            case DeviceConstants.PROFILE_CAR_PLAY:
                operation = getOperationTypeOfCarPlay(profileStatus, connectionType);
                break;

            case DeviceConstants.PROFILE_ANDROID_AUTO:
                operation = getOperationTypeAndroidAuto(profileStatus, connectionType);
                break;

            case DeviceConstants.PROFILE_CAR_LIFE:
                /* CarLife support only wired connectionType.
                Sometimes connectionType may be invalid while connecting CarLife supported device in rear port
                to avoid this issue set connectionType = DeviceServiceConstants.ConnectionType.USB */
                operation = getOperationTypeOfCarLife(profileStatus, DeviceServiceConstants.ConnectionType.USB);
                break;

            case DeviceConstants.PROFILE_IPOD:
                if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_IPOD_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_IPOD_FORCE;
                } else {
                    //do nothing.
                }
                break;

            case DeviceConstants.PROFILE_MTP:
                if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_MTP_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_MTP_FORCE;
                } else {
                    //do nothing.
                }
                break;

            default:
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Invalid Function type ");
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_REQ_PROJ_TYPE,
                        operation,
                        "DeviceManagerSRVC ConnectionManager getRequestProjectionType invalid function type: ");
                break;
        }
        TraceLog.exitLog();
        return operation;
    }

    /**
     * @brief Method to get operation type of projection based on Connection type.
     * @param profileStatus : Profile status (Connect/Disconnect)
     * @param connectionType : Connection type (USB/Bluetooth)
     * @return int : Operation type.
     */
    private int getOperationTypeOfCarLife(int profileStatus, int connectionType) {
        TraceLog.entryLog();
        int operation = DeviceServiceConstants.ConnectionType.INVALID;
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_CONNECTION_TYPE,
                connectionType,
                "DeviceManagerSRVC ConnectionMGR getOperationTypeOfCarLife connectionType type : " + connectionType);
        switch (connectionType) {
            case DeviceServiceConstants.ConnectionType.BLUETOOTH:
                if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARLIFE_FORCE;
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_BT_UNHAND_CON_TP);
                }
                break;
            case DeviceServiceConstants.ConnectionType.USB:
                if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE;
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_USB_UNHAND_CON_TP);
                }
                break;
            default:
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_UNHANDLED_CON_TYPE);
                break;
        }

        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CarLife Operation type is "
                + operation + CM_CONN_TYPE + connectionType);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_OPERATION_TYPE,
                operation,
                "DeviceManagerSRVC ConnectionMGR getOperationTypeOfCarLife operation type : " + operation);

        return operation;
    }

    /**
     * @brief Method to get operation type of projection based on Connection type.
     * @param profileStatus : Profile status (Connect/Disconnect)
     * @param connectionType : Connection type (USB/Bluetooth)
     * @return int : Operation type.
     */
    private int getOperationTypeAndroidAuto(int profileStatus, int connectionType) {
        TraceLog.entryLog();
        int operation = DeviceServiceConstants.ConnectionType.INVALID;
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_CONNECTION_TYPE,
                connectionType,
                "DeviceManagerSRVC ConnectionMGR getOperationTypeAndroidAuto connectionType type : "
                        + connectionType);
        switch (connectionType) {
            case DeviceServiceConstants.ConnectionType.BLUETOOTH:
                if (mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()
                        && profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_MD;
                } else if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE;
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_BT_UNHAND_CON_TP);
                }
                break;
            case DeviceServiceConstants.ConnectionType.USB:
                if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE;
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_USB_UNHAND_CON_TP);
                }
                break;
            default:
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPEOFANDRAUTO_UNHANDLED_CON_TYPE);
                break;
        }

        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Android Auto Operation type is "
                + operation + CM_CONN_TYPE + connectionType);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_OPERATION_TYPE,
                operation,
                "DeviceManagerSRVC ConnectionMGR getOperationTypeAndroidAuto operation type : " + operation);

        return operation;
    }

    /**
     * @brief Method to get operation type of projection based on Connection type.
     * @param profileStatus : Profile status(Connect/Disconnect)
     * @param connectionType : Connection type (USB/Bluetooth)
     * @return int : Operation type.
     */
    private int getOperationTypeOfCarPlay(int profileStatus, int connectionType) {
        TraceLog.entryLog();
        int operation = DeviceServiceConstants.ConnectionType.INVALID;
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_CONNECTION_TYPE,
                connectionType,
                "DeviceManagerSRVC ConnectionMGR getOperationTypeOfCarPlay connectionType type : "
                        + connectionType);
        switch (connectionType) {
            case DeviceServiceConstants.ConnectionType.BLUETOOTH:
                if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE;
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled connection state");
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_BT_UNHAND_CON_TP);
                }
                break;
            case DeviceServiceConstants.ConnectionType.USB:
                if (profileStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE;
                } else if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    operation = DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE;
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled connection state");
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_USB_UNHAND_CON_TP);
                }
                break;
            default:
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_UNHANDLED_CON_TYPE);
                break;
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CarPlay Operation type is "
                + operation + CM_CONN_TYPE + connectionType);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_OPERATION_TYPE,
                operation,
                "DeviceManagerSRVC ConnectionMGR getOperationTypeOfCarPlay operation type : " + operation);

        return operation;
    }

    /**
     * @brief Method to notify when a devices is paired
     * @param bluetoothDevice : Instance of {@link BluetoothDevice}
     */
    public void notifyDevicePaired(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        if (bluetoothDevice != null && mCmsManager != null && mConnectionManagerCallbacks != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bluetoothDevice = [" + bluetoothDevice + "]");
            String macAddress = bluetoothDevice.getAddress();
            String deviceName = bluetoothDevice.getName();

            AddBtDeviceResult addBtDeviceResult = mCmsManager.addBtDevice(deviceName, macAddress);
            if (addBtDeviceResult != null) {
                int deviceId = addBtDeviceResult.getDeviceId();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "addBtDevice deviceId: " + deviceId);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CONNECTION_MANAGER_ADD_BT_DEVICE, deviceId);
                if (deviceId != DeviceServiceConstants.INDEX_MINUS_ONE) {
                    mConnectionManagerCallbacks.onCmsDeviceIdUpdated(macAddress, deviceId);
                    if (isIap2Supported(bluetoothDevice)) {
                        // CACDF-80379: If capUpdate is not done, pairing should be continued without projection
                        if (requestForceCapabilitiesUpdate(macAddress, deviceId, false)) {
                            // Wait for capability
                        } else {
                            mConnectionManagerCallbacks.notifyPairingSuccessStatus(macAddress, deviceId);
                        }
                    } else {
                        // CACDF-80407 : 2 sec delay for notifying pairing success status to HMI.
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "iap2 support not found");
                        mPairingSucessDeviceId = deviceId;
                        TimerTask timerTask = new TimerTask() {
                            @Override
                            public void run() {
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "pairingSuccessTimer executed");
                                sLogUtility.info(DeviceManagerServiceLogIds.CM_PAIRING_TIMER_EXECUTED);
                                mConnectionManagerCallbacks.notifyPairingSuccessStatus(macAddress, deviceId);
                                mPairingSuccessTimer = null;
                                mPairingSucessDeviceId = DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID;
                            }
                        };
                        // CACDF-119678: If Wifi_AA cap is present in CMS but not in DM, process the cap for DM.
                        if (isAndroidAutoSupported(deviceId)) {
                            mConnectionManagerCallbacks.onBluetoothDeviceCapabilitiesChanged(
                                    mCmsManager.getDeviceInformation(deviceId));
                        } else {
                            // If AndroidAuto capability is not yet known, proceed pairing without projection
                            // capability

                            // CACDF-150235 : Pairing success timer for AndroidAuto changed to 10 sec delay
                            // CACDF-154192 : Fix added to avoid NullPointerException.
                            mPairingSuccessTimer = new Timer();
                            mPairingSuccessTimer.schedule(timerTask, DeviceServiceConstants.TEN_SECOND_DELAY);
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "pairingSuccessTimer started");
                            sLogUtility.info(DeviceManagerServiceLogIds.CM_PAIRING_TIMER_STARTED);
                        }
                    }
                    checkUnknownDeviceCapabilityChange(macAddress);
                } else {
                    mConnectionManagerCallbacks.notifyPairingSuccessStatus(macAddress, deviceId);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ConnectionManager deviceId = "
                            + deviceId + "DeviceMacAddress : " + macAddress);
                }

            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "addBtDeviceResult is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "BluetoothDevice , mConnectionManagerCallbacks or mCmsManager is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_NDP_BLUETOOTH_MCMS_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if AndroidAuto capability is present in CMS but not in DM
     * @param deviceId : Id of device from CMS
     * @return boolean : true if AndroidAuto is present
     */
    private boolean isAndroidAutoSupported(int deviceId) {
        boolean isAndroidAutoSupported = false;
        if (mCmsManager != null && mConnectionManagerCallbacks != null) {
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceId);
            boolean isAaPresentInDm = (deviceData != null
                    && deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_ANDROID_AUTO));
            DeviceInformation deviceInfo = mCmsManager.getDeviceInformation(deviceId);
            isAndroidAutoSupported = (!isAaPresentInDm && deviceInfo != null && deviceInfo.getCapabilities() != null
                    && deviceInfo.getCapabilities().contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO));
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CM_IS_ANDROID_AUTO_SUPPORTED,
                deviceId + String.valueOf(isAndroidAutoSupported));
        return isAndroidAutoSupported;
    }

    /**
     * @brief Checks for wifi capabilities and decide whether to request for capUpdate or continue pairing
     * @param deviceId : Device Id.
     * @param connectionManagerId : ConnectionManger device id.
     * @param ignoreCurrentCap : If true, then #forceCapUpdate should be invoked to CMS regardless of current wifi_CP
     * @return boolean waitForCapabilityUpdate : true if cap update request is sent or
     *         if there is already updated capability
     */
    public boolean requestForceCapabilitiesUpdate(String deviceId, int connectionManagerId, boolean ignoreCurrentCap) {
        TraceLog.entryLog();
        boolean waitForCapabilityUpdate = false;
        if (mCmsManager != null) {
            DeviceInformation deviceInfo = getDeviceInfo(connectionManagerId);
            if (deviceInfo != null) {
                Set<String> capabilities = deviceInfo.getCapabilities();
                if (capabilities != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_FORCE_CAPABILITY_UPDATE_CURRENT,
                            capabilities.toString());
                    // For Lastmode cases, #forceCapUpdate should be invoked regardless of current cap
                    if (!capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY) || ignoreCurrentCap) {
                        waitForCapabilityUpdate = true;
                        sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_FORCE_CAPABILITY_UPDATE_DONE,
                                new Integer[]{connectionManagerId});
                        setForceCapUpdatingDevice(connectionManagerId);
                        mCmsManager.forceCapabilitiesUpdate(connectionManagerId);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "iap2 support found. calling "
                                + "forceCapabilitiesUpdate with deviceId = " + deviceId);
                    } else {
                        sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_FORCE_CAPABILITY_UPDATE_WIFI_CAP_FOUND);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device have wifi projection capability");
                        DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(connectionManagerId);
                        // CACDF-34967: Proceed pairing if wifi_cp is already known in cms
                        if (deviceData != null && deviceData.getProjectionCapabilities() != null
                                && deviceData.getProjectionCapabilities()
                                .contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)) {
                            // DM already knows about wifi_cp capability
                            // waitForCapabilityUpdate  should be false. So that pairing will be continued
                        } else {
                            // DM does not know about wifi_cp capability
                            sLogUtility.info(DeviceManagerServiceLogIds.CM_REQ_FORCE_CAP_UPDATE_CALL_CHANGED_STATUS);
                            waitForCapabilityUpdate = true;
                            mConnectionManagerCallbacks.onBluetoothDeviceCapabilitiesChanged(deviceInfo);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "capability is null");
                    sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_FORCE_CAPABILITY_UPDATE_NULL_CAP);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_INFO_NULL);
                sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_FORCE_CAPABILITY_UPDATE_NULL_DEVICE);

            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "mConnectionManagerCallbacks is null or mCmsManager is null");
            sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_FORCE_CAPABILITY_UPDATE_CMS_MANAGER_NULL);

        }
        String params = "deviceId=" + deviceId + ", connectionManagerId=" + connectionManagerId
                + ", ignoreCurrentCap=" + ignoreCurrentCap + ", waitForCapabilityUpdate=" + waitForCapabilityUpdate;
        sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_FORCE_CAPABILITIES_UPDATE, params);
        TraceLog.exitLog();
        return waitForCapabilityUpdate;
    }

    /**
     * @brief Method to check if given BluetoothDevice is iPhone or not
     * @param bluetoothDevice : Instance of BluetoothDevice
     * @return isIap2Supported : true = Device is iPhone, false = Device is not iPhone
     */
    public boolean isIap2Supported(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        boolean isIap2Supported = false;
        if (bluetoothDevice != null) {
            ParcelUuid[] uuids = bluetoothDevice.getUuids();
            if (uuids != null && uuids.length > DeviceServiceConstants.DEFAULT_ARRAY_INDEX) {
                List<ParcelUuid> uuidList = Arrays.asList(uuids);
                if (uuidList.contains(UUID_IAP2)) {
                    isIap2Supported = true;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "bluetoothDevice is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_II2S_BLUETOOTH_DEVICE_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CM_IS_IAP2_SUPPORTED, isIap2Supported);
        TraceLog.exitLog();
        return isIap2Supported;
    }

    /**
     * @brief Method used to get projection profiel connection status.
     * @param deviceData : Instance of DeviceData.
     * @param profileType : Profile type.
     * @return profileConnectionStatus : profile connection status.
     */
    public int getProjectionProfileConnectionStatus(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        int projectionStatus = DeviceConstants.DEFAULT_PROFILE_TYPE;
        if (deviceData != null && mCmsManager != null) {

            // Fix for CACDF-6602. If device have active capabilities
            // then connection type is based on the active capability.
            DeviceInformation deviceInformation = mCmsManager.getDeviceInformation(deviceData
                    .getConnectionManagerDevId());
            if (deviceInformation != null) {
                int connectionType;
                Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();
                if (activeCapabilities != null && !activeCapabilities.isEmpty()) {
                    connectionType = getConnectionTypeFromActiveCapabilities(deviceInformation);
                    if (connectionType == DeviceServiceConstants.ConnectionType.INVALID) {
                        connectionType = deviceData.getConnectionType();
                    }
                } else {
                    connectionType = deviceData.getConnectionType();
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getProjectionProfileConnectionStatus"
                        + "device connection type :" + connectionType);
                projectionStatus = getProjectionStatus(deviceData.getConnectionManagerDevId(),
                        connectionType, profileType);
                if (profileType == DeviceConstants.PROFILE_IPOD
                        || profileType == DeviceConstants.PROFILE_MTP) {
                    projectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null "
                    + "or mCmsManager is null");
        }
        TraceLog.exitLog();
        return projectionStatus;
    }

    /**
     * @brief Method used to get connection type of the device from active capabilities
     * @param deviceInformation : Device information
     * @return connection type : Connection type "0" for bluetooth and "1" for USB.
     */
    private int getConnectionTypeFromActiveCapabilities(DeviceInformation deviceInformation) {
        TraceLog.entryLog();
        int connectionType = DeviceServiceConstants.ConnectionType.INVALID;
        if (deviceInformation != null) {
            Set<String> activeCapabilities = deviceInformation.getActiveCapabilities();
            if (activeCapabilities != null && !activeCapabilities.isEmpty()) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ActiveCapabilities : "
                        + activeCapabilities);
                Iterator<String> iterator = activeCapabilities.iterator();
                while (iterator.hasNext()) {
                    String capability = iterator.next();
                    switch (capability) {
                        case DeviceServiceConstants.Capability.WIFI_CARPLAY:
                        case DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO:
                        case DeviceServiceConstants.Capability.WIFI_CARLIFE:
                            connectionType = DeviceServiceConstants.ConnectionType.BLUETOOTH;
                            break;

                        case DeviceServiceConstants.Capability.CARPLAY:
                        case DeviceServiceConstants.Capability.ANDROID_AUTO:
                        case DeviceServiceConstants.Capability.CARLIFE:
                            connectionType = DeviceServiceConstants.ConnectionType.USB;
                            break;

                        default:
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Unknown capability");
                            break;
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Active capabilities is null or empty");
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device connection type " + connectionType);
        TraceLog.exitLog();
        return connectionType;
    }

    /**
     * @brief Method used to get projection profiel connection status.
     * @param connectionManagerDevId : Connection manager id
     * @param connectionType : connection type
     * @param profileType : profile type
     * @return
     */
    public int getProjectionStatus(int connectionManagerDevId, int connectionType, int profileType) {
        TraceLog.entryLog();
        int profileConnectionStatus = DeviceConstants.ConnectionState.INVALID;
        if (mCmsManager != null) {
            DeviceInformation deviceInformation = mCmsManager
                    .getDeviceInformation(connectionManagerDevId);
            if (deviceInformation != null) {
                switch (profileType) {
                    case DeviceConstants.PROFILE_ANDROID_AUTO:
                        profileConnectionStatus = getCapabilityStateOfAndroidAuto(deviceInformation,
                                connectionType);
                        break;
                    case DeviceConstants.PROFILE_CAR_PLAY:
                        profileConnectionStatus = getCapabilityStateOfCarPlay(deviceInformation,
                                connectionType);
                        break;
                    case DeviceConstants.PROFILE_CAR_LIFE:
                        profileConnectionStatus = getCapabilityStateOfCarLife(deviceInformation,
                                connectionType);
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled Profile type");
                        sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETPROJSTATUS_UNHANDLD_PROF_TP);
                        break;
                }

            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_GPS_DEVICE_INFORMATION_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GPS_MCMS_MANAGER_NULL);
        }
        TraceLog.exitLog();
        return profileConnectionStatus;
    }

    /**
     * @brief Method to get capability state of Android Auto
     * @param deviceInformation : Instance of {@link DeviceInformation}
     * @param connectionType : Device connection type (USB/Bluetooth)
     * @return capabilityState : capability state include
     *         DeviceServiceConstants.DeviceCapabilityState.ACTIVE,
     *         DeviceServiceConstants.DeviceCapabilityState.DISACTIVE,
     *         DeviceServiceConstants.DeviceCapabilityState.STANDBY,
     *         DeviceServiceConstants.DeviceCapabilityState.DISPOSING.
     */
    private int getCapabilityStateOfAndroidAuto(DeviceInformation deviceInformation, int connectionType) {
        TraceLog.entryLog();
        int capabilityState = DeviceServiceConstants.DeviceCapabilityState.INVALID;
        if (deviceInformation != null) {
            switch (connectionType) {
                case DeviceServiceConstants.ConnectionType.USB:
                    capabilityState = deviceInformation.getCapabilityState(
                            DeviceServiceConstants.Capability.ANDROID_AUTO);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "connection type USB and capabilityState = " + capabilityState
                                    + " capability =  " + DeviceServiceConstants.Capability.ANDROID_AUTO);
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_USB_CPB_STATE,
                            capabilityState,
                            "DeviceManagerSRVC ConnectionMGR getCapabilityStateOfAndroidAuto USB capabilityState : "
                                    + capabilityState);
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_USB_CAPABILTY,
                            DeviceServiceConstants.Capability.ANDROID_AUTO,
                            "DeviceManagerSRVC ConnectionMGR getCapabilityStateOfAndroidAuto USB capability : "
                                    + DeviceServiceConstants.Capability.ANDROID_AUTO);
                    break;
                case DeviceServiceConstants.ConnectionType.BLUETOOTH:
                    capabilityState = deviceInformation.getCapabilityState(
                            DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "connection type Bluetooth and capabilityState = "
                                    + capabilityState
                                    + CM_CAPABILITY + DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_BT_CPB_STATE,
                            capabilityState,
                            "DeviceManagerSRVC ConnectionMGR getCapabilityStateOfAndroidAuto BT capabilityState : "
                                    + capabilityState);
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_BT_CAPABILTY,
                            DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO,
                            "DeviceManagerSRVC ConnectionMGR getCapabilityStateOfAndroidAuto BT capability : "
                                    + DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
                    break;
                default:
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_UNHDL_CN_TYPE);
                    break;
            }

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GCSOAA_DEVICE_INFORMATION_NULL);
        }
        TraceLog.exitLog();
        return getProfileConnectionStatus(capabilityState);
    }

    /**
     * @brief Method to get capability state of Car Play.
     * @param deviceInformation : Instance of {@link DeviceInformation}
     * @param connectionType : Device connection type (USB/Bluetooth)
     * @return capabilityState : capability state include
     *         DeviceServiceConstants.DeviceCapabilityState.ACTIVE,
     *         DeviceServiceConstants.DeviceCapabilityState.DISACTIVE,
     *         DeviceServiceConstants.DeviceCapabilityState.STANDBY,
     *         DeviceServiceConstants.DeviceCapabilityState.DISPOSING.
     */
    private int getCapabilityStateOfCarPlay(DeviceInformation deviceInformation, int connectionType) {
        TraceLog.entryLog();
        int capabilityState = DeviceServiceConstants.DeviceCapabilityState.INVALID;
        if (deviceInformation != null) {
            switch (connectionType) {
                case DeviceServiceConstants.ConnectionType.USB:
                    capabilityState = deviceInformation.getCapabilityState(
                            DeviceServiceConstants.Capability.CARPLAY);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "connection type USB and capabilityState = "
                                    + capabilityState + CM_CAPABILITY + DeviceServiceConstants.Capability.CARPLAY);
                    break;
                case DeviceServiceConstants.ConnectionType.BLUETOOTH:
                    capabilityState = deviceInformation.getCapabilityState(
                            DeviceServiceConstants.Capability.WIFI_CARPLAY);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "connection type Bluetooth and capabilityState = " + capabilityState
                                    + CM_CAPABILITY + DeviceServiceConstants.Capability.WIFI_CARPLAY);
                    break;
                default:
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARPLAY_UNHDL_CN_TYPE);
                    break;
            }
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARPLAY_CPB_STATE,
                    capabilityState,
                    "DeviceManagerSRVC ConnectionMGR getCapabilityStateOfCarPlay USB capabilityState : "
                            + capabilityState);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GCSOCP_DEVICE_INFORMATION_NULL);
        }
        TraceLog.exitLog();
        return getProfileConnectionStatus(capabilityState);
    }

    /**
     * @brief Method to get capability state of Car life.
     * @param deviceInformation : Instance of {@link DeviceInformation}
     * @param connectionType : Device connection type (USB/Bluetooth)
     * @return capabilityState : capability state include
     *         DeviceServiceConstants.DeviceCapabilityState.ACTIVE,
     *         DeviceServiceConstants.DeviceCapabilityState.DISACTIVE,
     *         DeviceServiceConstants.DeviceCapabilityState.STANDBY,
     *         DeviceServiceConstants.DeviceCapabilityState.DISPOSING.
     */
    private int getCapabilityStateOfCarLife(DeviceInformation deviceInformation, int connectionType) {
        TraceLog.entryLog();
        int capabilityState = DeviceServiceConstants.DeviceCapabilityState.INVALID;
        if (deviceInformation != null) {
            switch (connectionType) {
                case DeviceServiceConstants.ConnectionType.USB:
                    capabilityState = deviceInformation.getCapabilityState(
                            DeviceServiceConstants.Capability.CARLIFE);
                    break;
                case DeviceServiceConstants.ConnectionType.BLUETOOTH:
                    capabilityState = deviceInformation.getCapabilityState(
                            DeviceServiceConstants.Capability.WIFI_CARLIFE);
                    break;
                default:
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_UNHANDLED_CONN_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARLIFE_UNHDL_CN_TYPE);
                    break;
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GCSOCL_DEVICE_INFORMATION_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARLIFE_CPB_STATE_CONN_TYPE,
                new Integer[]{capabilityState, connectionType},
                "DeviceManagerSRVC ConnectionMGR getCapabilityStateOfCarPlay USB capabilityState : "
                        + capabilityState + ", connectionType : " + connectionType);
        TraceLog.exitLog();
        return getProfileConnectionStatus(capabilityState);
    }

    /**
     * @brief Method to get profile connection status from capability state.
     * @param capabilityState : Device capability state
     * @return int : Profile connection status.
     */
    public int getProfileConnectionStatus(int capabilityState) {
        TraceLog.entryLog();
        int profileConnectionStatus = DeviceConstants.ConnectionState.INVALID;
        if (capabilityState == DeviceServiceConstants.DeviceCapabilityState.ACTIVE
                || capabilityState == DeviceServiceConstants.DeviceCapabilityState.STANDBY) {
            profileConnectionStatus = DeviceConstants.ConnectionState.CONNECTED;
        } else if (capabilityState == DeviceServiceConstants.DeviceCapabilityState.DISACTIVE
                || capabilityState == DeviceServiceConstants.DeviceCapabilityState.DISPOSING) {
            profileConnectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Invalid capability state");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_PROF_CON_STATUS_INVALID_CPB_STATE,
                    "DeviceManagerSRVC ConnectionMGR getProfileConnectionStatus invalid capability state",
                    "DeviceManagerSRVC ConnectionMGR getProfileConnectionStatus invalid capability state");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "ProfileConnection status : " + profileConnectionStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_PROF_CON_STATUS,
                profileConnectionStatus,
                "DeviceManagerSRVC ConnectionMGR getProfileConnectionStatus return status : "
                        + profileConnectionStatus);
        return profileConnectionStatus;
    }

    /**
     * @brief Method to get Active Projection List.
     * @return List &lt;DeviceInformation&gt; : Profile connection status.
     */
    public List<DeviceInformation> getActiveProjectionList() {
        TraceLog.entryLog();
        DeviceQuery deviceQuery = createActiveCapabilityQueryForProjection(DeviceServiceConstants
                .Capability.WIFI_CARPLAY)
                .or(createActiveCapabilityQueryForProjection(DeviceServiceConstants.Capability.ANDROID_AUTO))
                .or(createActiveCapabilityQueryForProjection(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO))
                .or(createActiveCapabilityQueryForProjection(DeviceServiceConstants.Capability.CARPLAY))
                .or(createActiveCapabilityQueryForProjection(DeviceServiceConstants.Capability.CARLIFE))
                .or(createActiveCapabilityQueryForProjection(DeviceServiceConstants.Capability.WIFI_CARLIFE));
        List<DeviceInformation> deviceList = getDevicesByQuery(deviceQuery);
        if (deviceList != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_LIST_SIZE + deviceList.size());
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GET_ACTIVE_PROJ_LIST_SIZE,
                    deviceList.size(),
                    "DeviceManagerSRVC ConnectionMGR getActiveProjectionList list size : " + deviceList.size());
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GAPL_DEVICE_LIST_NULL);
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Method to get Active Projection active or not.
     * @return boolean : Projection Active Status.
     */
    public boolean getActiveProjectionListForMenubarIconStatus() {
        TraceLog.entryLog();
        boolean isProjectionActive = false;
        DeviceQuery deviceQuery = createActiveCapabilityQuery(DeviceServiceConstants
                .Capability.WIFI_CARPLAY)
                .or(createActiveCapabilityQuery(DeviceServiceConstants.Capability.ANDROID_AUTO))
                .or(createActiveCapabilityQuery(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO))
                .or(createActiveCapabilityQuery(DeviceServiceConstants.Capability.CARPLAY));
        List<DeviceInformation> deviceList = getDevicesByQuery(deviceQuery);
        if (deviceList != null && !deviceList.isEmpty()) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_LIST_SIZE + deviceList.size());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_CON_MGR_GET_ACTIVE_PROJ_LIST_SIZE, deviceList.size());
            //CACDF-147975:we consider a projection as active if the state is either STANDBY
            // or ACTIVE and as disconnected if the state is either INACTIVE or DISPOSING
            for (DeviceInformation deviceInformation : deviceList) {
                if (deviceInformation != null) {
                    int capabilityStateCarplay = deviceInformation
                            .getCapabilityState(DeviceServiceConstants.Capability.CARPLAY);
                    int capabilityStateWifiCarplay = deviceInformation
                            .getCapabilityState(DeviceServiceConstants.Capability.WIFI_CARPLAY);
                    int capabilityStateAndroidAuto = deviceInformation
                            .getCapabilityState(DeviceServiceConstants.Capability.ANDROID_AUTO);
                    int capabilityStateWifiAndroidAuto = deviceInformation
                            .getCapabilityState(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "getCapabilityState - " + new Integer[]{capabilityStateCarplay,
                            capabilityStateWifiCarplay, capabilityStateAndroidAuto,
                            capabilityStateWifiAndroidAuto});
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CPM_CAPABILITIES_VALUE, new Integer[]{capabilityStateCarplay,
                                capabilityStateWifiCarplay, capabilityStateAndroidAuto,
                                capabilityStateWifiAndroidAuto});
                    if ((getProfileConnectionStatus(capabilityStateCarplay)
                            == DeviceConstants.ConnectionState.CONNECTED)
                            || (getProfileConnectionStatus(capabilityStateWifiCarplay)
                            == DeviceConstants.ConnectionState.CONNECTED)
                            || (getProfileConnectionStatus(capabilityStateAndroidAuto)
                            == DeviceConstants.ConnectionState.CONNECTED)
                            || (getProfileConnectionStatus(capabilityStateWifiAndroidAuto)
                            == DeviceConstants.ConnectionState.CONNECTED)) {
                        isProjectionActive = true;
                        break;
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "deviceInformation is null");
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CPM_DEVICE_INFORMATION_NULL, "deviceInformation is null");
                }
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GAPLFMIS_DEVICE_LIST_NULL);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceListNullOREmpty - "
                    + deviceList);
        }
        TraceLog.exitLog();
        return isProjectionActive;
    }

    /**
     * @brief Returns a {@link DeviceQuery} for getting devices with not dis-active capability
     * @param capability : Capability for checking status
     * @return DeviceQuery
     */
    private DeviceQuery createActiveCapabilityQuery(String capability) {
        return new DeviceQuery().notDisactCapability(capability);
    }

    /**
     * @brief Returns a {@link DeviceQuery} for getting devices with not dis-active capability
     * @param capability : Capability for checking status
     * @return DeviceQuery
     */
    private DeviceQuery createActiveCapabilityQueryForProjection(String capability) {
        return new DeviceQuery().actCapability(capability).and(new DeviceQuery().hasCapability(capability));
    }

    /**
     * @brief Returns list of devices based on query
     * @param query : Instance of {@link DeviceQuery}
     * @return List of devices
     */
    public List<DeviceInformation> getDevicesByQuery(@NonNull DeviceQuery query) {
        TraceLog.entryLog();
        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        if (mCmsManager != null) {
            deviceInformationList = mCmsManager.getDevicesByQuery(query);
            if (deviceInformationList != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDevicesByQuery size = "
                        + deviceInformationList.size());
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_GETDEVICEBYQUERY_QUERY_STRING,
                        deviceInformationList.size());
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceInformationList is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MGR_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GDBQ_MCMS_MANAGER_NULL);
        }
        TraceLog.exitLog();
        return deviceInformationList;
    }

    /**
     * @brief Method used to check whether the operation is wired or not.
     * @param operation : Contains the operation details
     * @return boolean : true if operation is active
     */
    public boolean isWiredOperation(int operation) {
        boolean isWired = false;

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "operation = " + operation);
        sLogUtility.info(DeviceManagerServiceLogIds.DM_CM_IS_WIRED_OPREATION_TYPE, operation);
        switch (operation) {
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARLIFE_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_MD:
                isWired = false;
                break;

            case DeviceServiceConstants.RequestAction.EV_START_CARPLAY_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_IPOD_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_IPOD_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_MTP_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_MTP_FORCE:
                isWired = true;
                break;

            default:
                TraceLog.log(DeviceServiceConstants.TAG, CM_CASE_NOT_HNDLD);
                break;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isWired = " + isWired);
        sLogUtility.info(DeviceManagerServiceLogIds.DM_CM_IS_WIRED_OPREATION, isWired);
        return isWired;
    }

    /**
     * @brief Checks if device has active projection
     * @param connectionManagerDevId : Contains connection manager Id
     * @return true if projection is active
     */
    public boolean isProjectionActiveForDevice(int connectionManagerDevId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "connectionManagerDevId = [" + connectionManagerDevId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.DM_CM_IS_PROJECTION_DEVICE_ACTIVE_DEVICE_ID,
                connectionManagerDevId);
        boolean isProjectionActive = false;
        List<DeviceInformation> activeProjectionList = getActiveProjectionList();
        if (activeProjectionList != null) {
            for (DeviceInformation deviceInformation : activeProjectionList) {
                if (deviceInformation.getId() == connectionManagerDevId) {
                    isProjectionActive = true;
                    break;
                }
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "activeProjectionList "
                    + CM_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionActive = ["
                + isProjectionActive + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.DM_CM_IS_PROJECTION_DEVICE_ACTIVE,
                isProjectionActive);
        TraceLog.exitLog();
        return isProjectionActive;
    }

    /**
     * @brief Checks if device has active projection
     * @param btAddress : Bluetooth address of device
     * @return true if projection is active
     */
    public boolean isProjectionActive(String btAddress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "btAddress = [" + btAddress + "]");
        boolean isProjectionActive = false;
        if (mConnectionManagerCallbacks != null && btAddress != null) {
            DeviceData deviceData = mConnectionManagerCallbacks.getDeviceData(btAddress);
            if (deviceData != null) {
                int connectionManagerDevId = deviceData.getConnectionManagerDevId();
                List<DeviceInformation> activeProjectionList = getActiveProjectionList();
                if (activeProjectionList != null) {
                    for (DeviceInformation deviceInformation : activeProjectionList) {
                        if (deviceInformation.getId() == connectionManagerDevId) {
                            isProjectionActive = true;
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "activeProjectionList "
                            + CM_IS_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManagerCallbacks"
                    + " is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionActive = ["
                + isProjectionActive + "]");
        TraceLog.exitLog();
        return isProjectionActive;
    }

    /**
     * @brief : Method to get UsbDevice by deviceId
     * @param deviceId : Connection manager dev id
     * @return : USB device object instance
     */
    public UsbDevice getUsbDeviceById(int deviceId) {
        UsbDevice usbDevice = null;
        TraceLog.entryLog();
        if (mCmsManager != null) {
            usbDevice = mCmsManager.getUsbDeviceById(deviceId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getLastActivedCapability called "
                    + "Usb Device - " + usbDevice);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, CM_CMS_MANAGER_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_GUDBI_MCMS_MANAGER_NULL);
        }

        TraceLog.exitLog();
        return usbDevice;
    }

    /**
     * @brief Send broadcast to PhoneHMI to show device list screen
     */
    public void showDeviceListScreen() {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_TAB_POSITION, DeviceServiceConstants.DEVICES_TAB);
        Intent phoneIntent = new Intent(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
        sendBroadcastIntent(phoneIntent);
        Intent activityIntent = mContext.getPackageManager()
                .getLaunchIntentForPackage(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
        mContext.startActivity(activityIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Send explicit intent broadcast to PhoneHMI
     * @param implicitIntent : Implicit intent
     */
    private void sendBroadcastIntent(Intent implicitIntent) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "sendBroadcastIntent");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                mContext.sendBroadcast(explicitIntent, DeviceServiceConstants
                        .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check device has specific capability
     * @param connectionManagerId : Connection mannager dev id as integer
     * @param operation : action to perform
     * @return true if device has capability , else false
     */
    public boolean checkDeviceHasCapability(int connectionManagerId, int operation) {
        TraceLog.entryLog();
        boolean hasCapability = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID + connectionManagerId
                + CM_OPERATION + operation + "]");
        DeviceInformation deviceInformation = getDeviceInfo(connectionManagerId);
        if (deviceInformation != null) {
            Set<String> capabilities = deviceInformation.getCapabilities();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CAPABILITIES + capabilities
                    + "]");
            if (capabilities != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_CHECK_DEVICE_HAS_CAPABILITIES,
                        capabilities.toString());
                if (capabilities.contains(getCapabilityFromOperation(operation))) {
                    hasCapability = true;
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CAP_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "hasCapability = [" + hasCapability + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_CHECK_DEVICE_HAS_CAPABILITY,
                new Integer[]{connectionManagerId, operation, hasCapability ? 1 : 0});
        TraceLog.exitLog();
        return hasCapability;
    }

    /**
     * @brief Method to get Capability from operation
     * @param operation : string capability
     * @return integer capability action will be returned
     */
    private String getCapabilityFromOperation(int operation) {

        String capabilityAction = DeviceServiceConstants.CONST_EMPTY;

        switch (operation) {
            case DeviceServiceConstants.RequestAction.EV_START_CARPLAY_AUTO:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_CARPLAY;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_CARPLAY;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_CARPLAY;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_AUTO:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARLIFE_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_CARLIFE;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_CARLIFE;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_AUTO:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_IPOD_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_USB_IPOD;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_IPOD_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_USB_IPOD;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_MTP_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_MTP;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_MTP_FORCE:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_MTP;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_MD:
                capabilityAction = DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
                break;
            default:
                TraceLog.log(DeviceServiceConstants.TAG,
                        "capability case not handled, capability - " + operation);
                break;

        }
        return capabilityAction;
    }

    /**
     * @brief Requests projection triggered with icon click
     * @param deviceData : Instance of DeviceData
     * @param profileType : ProfileType of projection
     */
    public void requestClickedWifiStartProjection(DeviceData deviceData, int profileType, Set<String> capabilities) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData = [" + deviceData + "], profileType = ["
                    + profileType + "]");
            int connectionManagerDevId = deviceData.getConnectionManagerDevId();
            int operation = DeviceServiceConstants.INVALID_OPERATION;

            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION,
                    new Integer[]{connectionManagerDevId, profileType});
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_CAPABILITIES, "" + capabilities);
            DeviceInformation devInfo = null;
            if (mCmsManager != null) {
                devInfo = mCmsManager.getDeviceInformation(deviceData.getConnectionManagerDevId());
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mCmsManager is null");
            }
            // CACDF-81383: For carlife supported device, ignore empty usb list only if requesting profile is carlife
            if (devInfo != null && capabilities != null && (isUsbConnectedDevice(devInfo)
                    || (profileType == DeviceConstants.PROFILE_CAR_LIFE && isCarLifeCapabilityFound(devInfo)))) {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_USB_DEVICE);
                if (profileType == DeviceConstants.PROFILE_ANDROID_AUTO && capabilities.contains(
                        DeviceServiceConstants.Capability.ANDROID_AUTO)) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE;
                } else if (profileType == DeviceConstants.PROFILE_CAR_PLAY && capabilities.contains(
                        DeviceServiceConstants.Capability.CARPLAY)) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE;
                } else if (profileType == DeviceConstants.PROFILE_CAR_LIFE && capabilities.contains(
                        DeviceServiceConstants.Capability.CARLIFE)) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE;
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "invalid operation = " + operation);
                }
            } else if (deviceData.getSupportingProfiles() != null
                    && capabilities != null
                    && deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_HFP)) {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_HFP_FOUND);
                if (profileType == DeviceConstants.PROFILE_ANDROID_AUTO && capabilities.contains(
                        DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE;
                } else if (profileType == DeviceConstants.PROFILE_CAR_PLAY && capabilities.contains(
                        DeviceServiceConstants.Capability.WIFI_CARPLAY)) {
                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE;
                } else if (devInfo != null && isUsbConnectedDevice(devInfo)) {
                    //CACDF-19911
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_USB_DEVICE);
                    if (profileType == DeviceConstants.PROFILE_ANDROID_AUTO && capabilities.contains(
                            DeviceServiceConstants.Capability.ANDROID_AUTO)) {
                        operation = DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE;
                    } else if (profileType == DeviceConstants.PROFILE_CAR_PLAY && capabilities.contains(
                            DeviceServiceConstants.Capability.CARPLAY)) {
                        operation = DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE;
                    } else {
                        // do nothing
                    }
                } else {
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "invalid operation = " + operation);
                }
            } else {
                //do nothing.
            }
            if (operation == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE) {
                createRequestReason(connectionManagerDevId, DeviceServiceConstants.RequestReason.USER_REQUEST);
            }
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_OPERATION, operation);
            IConnectionManagementServiceCallback callback = new ClickedRequestProjectionCallback(
                    connectionManagerDevId, profileType, operation, false);
            requestProjectionByType(connectionManagerDevId, operation, callback);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check is CarLife capability found or not
     * @return : true if CarLife connected device
     */
    private boolean isCarLifeCapabilityFound(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        boolean isCarLifeCapabilityFound = false;
        if (deviceInfo != null) {
            int connectionManagerDeviceId = deviceInfo.getId();
            String portType = getDevicePortType(connectionManagerDeviceId);
            Set<String> capabilities = deviceInfo.getCapabilities();
            if (capabilities != null) {
                if (capabilities.contains(DeviceServiceConstants.Capability.CARLIFE)
                        && !DeviceServiceConstants.USB_TYPE_INVALID.equals(portType)) {
                    isCarLifeCapabilityFound = true;
                }
            }
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_IS_CARLIFE_CONNECTED_DEVICE,
                isCarLifeCapabilityFound);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isCarLifeConnected " + isCarLifeCapabilityFound);
        TraceLog.exitLog();
        return isCarLifeCapabilityFound;
    }

    /**
     * @brief Notifies call end status
     */
    public void notifyCallEnded() {
        TraceLog.entryLog();
        if (mContext != null) {
            Intent intent = createExplicitIntent();
            intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.CALL_ENDED);
            intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
            mContext.sendBroadcast(intent, DeviceServiceConstants
                    .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "broadcast sent PopupType.CALL_ENDED");
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CM_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to get profile from action
     * @param action : Action received
     * @return : Connection profile
     */
    public int getProfileFromAction(int action) {
        int profile = DeviceServiceConstants.INDEX_MINUS_ONE;
        switch (action) {
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_MD:
                profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                break;
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_CARPLAY_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE:
                profile = DeviceConstants.PROFILE_CAR_PLAY;
                break;
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARLIFE_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_AUTO:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARLIFE_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE:
                profile = DeviceConstants.PROFILE_CAR_LIFE;
                break;
            default:
                TraceLog.log(DeviceServiceConstants.TAG, CM_CASE_NOT_HNDLD);
                break;
        }
        return profile;
    }

    /**
     * @brief Add deviceId to mProjectionRequestOngoingDevices list showing that projection
     *        request is ongoing
     * @param connectionManagerId : DeviceId of projection request ongoing device
     * @param profileType : Projection request ongoing profile type
     */
    private void setProjectionRequestOngoingDevice(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .SET_PROJECTION_REQUEST_ONGOING_DEVICE_CONNECTION_MANAGER_ID,
                "connectionManagerId: " + connectionManagerId);
        if (!mProjectionRequestOngoingDevices.contains(connectionManagerId)) {
            mProjectionRequestOngoingDevices.add(connectionManagerId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mProjectionRequestOngoingDevices"
                    + " already contains deviceId " + connectionManagerId);
        }

        if (!mProjectionRequestOngoingProfileMap.containsKey(connectionManagerId)) {
            mProjectionRequestOngoingProfileMap.put(connectionManagerId, profileType);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mProjectionRequestOngoingProfileMap"
                    + " already contains deviceId " + connectionManagerId);
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .SET_PROJECTION_REQUEST_ONGOING_DEVICE_PROJECTION_ONGOING_DEVICES,
                mProjectionRequestOngoingDevices.toString()
                        + " ProjectionRequestOngoingProfileMap "
                        + mProjectionRequestOngoingProfileMap.toString());
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_PROJ_REQ_ONG_DEV
                + mProjectionRequestOngoingDevices + "]" + mProjectionRequestOngoingProfileMap.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Remove deviceId from mProjectionRequestOngoingDevices list showing that projection
     *        request is completed for device
     * @param connectionManagerId : DeviceId of projection request ongoing device
     */
    public void unSetProjectionRequestOngoingDevice(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                .UNSET_PROJECTION_REQUEST_ONGOING_DEVICE_CONNECTION_MANAGER_ID, "connectionManagerId: "
                + connectionManagerId);
        // Reset request reason to default
        if (mIsStartRequestReasonToMdSend) {
            sLogUtility.info(DeviceManagerServiceLogIds.CM_RESET_PROJECTION_EXTRA_VALUE);
            setRequestReason(connectionManagerId, true);
        }
        if (mProjectionRequestOngoingDevices.contains(connectionManagerId)) {
            mProjectionRequestOngoingDevices.remove(Integer.valueOf(connectionManagerId));
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mProjectionRequestOngoingDevices"
                    + " does not contain deviceId " + connectionManagerId);
        }

        if (mProjectionRequestOngoingProfileMap.containsKey(connectionManagerId)) {
            mProjectionRequestOngoingProfileMap.remove(connectionManagerId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mProjectionRequestOngoingProfileMap"
                    + " does not contain deviceId " + connectionManagerId);
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .UNSET_PROJECTION_REQUEST_ONGOING_DEVICE_PROJECTION_ONGOING_DEVICES,
                mProjectionRequestOngoingDevices.toString()
                        + " ProjectionRequestOngoingProfileMap "
                        + mProjectionRequestOngoingProfileMap.toString());

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_PROJ_REQ_ONG_DEV
                + mProjectionRequestOngoingDevices + "]" + mProjectionRequestOngoingProfileMap.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to removeProjectionActiveDevicesFromCms
     * @param connectionManagerId : Connection manager dev id
     * @return mProjectionActiveDevicesFromCms will be returned as integer list
     */
    public List<Integer> removeProjectionActiveDevicesFromCms(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        Iterator<Integer> iterator = mProjectionActiveDevicesFromCms.iterator();
        while (iterator.hasNext()) {
            Integer value = iterator.next();
            if (value != null && value == connectionManagerId) {
                iterator.remove();
            }
        }
        TraceLog.exitLog();
        return new ArrayList<>(mProjectionActiveDevicesFromCms);
    }

    /**
     * @brief Method to addProjectionActiveDevicesFromCms
     * @param connectionManagerId : Connection manager dev id
     */
    public void addProjectionActiveDevicesFromCms(int connectionManagerId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        if (!mProjectionActiveDevicesFromCms.contains(connectionManagerId)) {
            mProjectionActiveDevicesFromCms.add(connectionManagerId);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mProjectionActiveDevicesFromCms"
                    + " already contains device");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check isProjectionActiveDeviceFromCms
     * @param connectionManagerId : Connection manager dev id
     * @return true if isProjectionActiveDeviceFromCms else false
     */
    public boolean isProjectionActiveDeviceFromCms(int connectionManagerId) {
        TraceLog.entryLog();
        boolean isProjectionActiveDeviceFromCms = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID
                + connectionManagerId + "]");
        if (mProjectionActiveDevicesFromCms.contains(connectionManagerId)) {
            isProjectionActiveDeviceFromCms = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionActiveDeviceFromCms = ["
                + isProjectionActiveDeviceFromCms + "]");
        TraceLog.exitLog();
        return isProjectionActiveDeviceFromCms;
    }

    /**
     * @brief Function which will return the Android auto connected device list
     * @return List&lt;DeviceInformation&gt; : List of devices
     */
    public List<DeviceInformation> getAaConnectedDeviceList() {
        TraceLog.entryLog();
        DeviceQuery deviceQuery = createActiveCapabilityQuery(DeviceServiceConstants.Capability.ANDROID_AUTO)
                .or(createActiveCapabilityQuery(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO));
        List<DeviceInformation> deviceList = getDevicesByQuery(deviceQuery);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_LIST_SIZE + deviceList.size());
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Function which will return the Carplay connected device list
     * @return List&lt;DeviceInformation&gt; : List of devices
     */
    public List<DeviceInformation> getCpConnectedDeviceList() {
        TraceLog.entryLog();
        DeviceQuery deviceQuery = createActiveCapabilityQuery(DeviceServiceConstants.Capability.WIFI_CARPLAY)
                .or(createActiveCapabilityQuery(DeviceServiceConstants.Capability.CARPLAY));
        List<DeviceInformation> deviceList = getDevicesByQuery(deviceQuery);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_LIST_SIZE + deviceList.size());
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Function which will return the Carlife connected device list
     * @return List&lt;DeviceInformation&gt; : List of devices
     */
    public List<DeviceInformation> getClConnectedDeviceList() {
        TraceLog.entryLog();
        DeviceQuery deviceQuery = createActiveCapabilityQuery(DeviceServiceConstants.Capability.CARLIFE)
                .or(createActiveCapabilityQuery(DeviceServiceConstants.Capability.WIFI_CARLIFE));
        List<DeviceInformation> deviceList = getDevicesByQuery(deviceQuery);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEV_LIST_SIZE + deviceList.size());
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Method to check given operation is projection start request
     * @param operation : Projection operation type
     * @return boolean : Return true when it is projection start request otherwise false.
     */
    private boolean isProjectionStartOperation(int operation) {
        TraceLog.entryLog();
        boolean isProjectionStartOperation = false;

        switch (operation) {
            case DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_MD:
                isProjectionStartOperation = true;
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unhandled request action");
                break;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isProjectionStartOperation :"
                + isProjectionStartOperation);
        TraceLog.exitLog();
        return isProjectionStartOperation;
    }

    /**
     * @brief Method used to get device's current active capability
     * @param connectionManagerId : Connection manager id of the device.
     * @return String : active capability of the device
     */
    public String getActiveCapability(int connectionManagerId) {
        TraceLog.exitLog();
        String activeCapability = "";
        if (mCmsManager != null) {
            DeviceInformation deviceInformation = getDeviceInfo(connectionManagerId);
            if (deviceInformation != null && deviceInformation.getActiveCapabilities() != null
                    && !deviceInformation.getActiveCapabilities().isEmpty()) {
                activeCapability = getActiveProjectionCapability(deviceInformation.getActiveCapabilities());
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " activeCapability is " + activeCapability);
        TraceLog.exitLog();
        return activeCapability;
    }

    /**
     * @brief Method used to get device's current active capability from set of capabilities
     * @param activeCapabilities : Set of active capabilities.
     * @return String : active capability of the device
     */
    public String getActiveProjectionCapability(Set<String> activeCapabilities) {
        String activeCapability = "";
        Iterator<String> iterator = activeCapabilities.iterator();
        while (iterator.hasNext()) {
            String capability = iterator.next();
            switch (capability) {
                case DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO:
                    activeCapability = DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO;
                    break;
                case DeviceServiceConstants.Capability.WIFI_CARLIFE:
                    activeCapability = DeviceServiceConstants.Capability.WIFI_CARLIFE;
                    break;
                case DeviceServiceConstants.Capability.WIFI_CARPLAY:
                    activeCapability = DeviceServiceConstants.Capability.WIFI_CARPLAY;
                    break;
                case DeviceServiceConstants.Capability.CARPLAY:
                    activeCapability = DeviceServiceConstants.Capability.CARPLAY;
                    break;
                case DeviceServiceConstants.Capability.ANDROID_AUTO:
                    activeCapability = DeviceServiceConstants.Capability.ANDROID_AUTO;
                    break;
                case DeviceServiceConstants.Capability.CARLIFE:
                    activeCapability = DeviceServiceConstants.Capability.CARLIFE;
                    break;
                default:
                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Unknown capability");
                    break;
            }
        }
        return activeCapability;
    }

    /**
     * @brief Checks if there is any active timer for disconnecting HFP. If projection is requesting for same device,
     *        then HFP disconnection is cancelled. If projection is requested for another device, then HFP disconnection
     *        is executed immediately. Timer is terminated afterwards.
     * @param connectionManagerId : connectionManagerId of projection requesting device.
     */
    private synchronized void checkHfpDisconnectTimer(int connectionManagerId, int operation) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CONN_MGR_ID + connectionManagerId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_DEVICE,
                connectionManagerId);
        if (isProjectionStartOperation(operation)) {
            if (mHfpDisconnectTimer != null && mHfpDisconnectTimerTask != null) {
                if (mHfpDisconnectTimerTask.mConnectionManagerId == connectionManagerId) {
                    // Requesting projection for same device. HFP disconnection will be cancelled.
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "same device. cancelling HFP disconnection.");
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_SAME_DEVICE_HFP_NOT_DISCONNECTING);
                } else {
                    // Requesting projection for another device. Executing timer now. Disconnecting HFP.
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "different device. disconnecting HFP now.");
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_DIFFERENT_DEVICE_HFP_DISCONNECTING);
                    mHfpDisconnectTimerTask.run();
                }
                // Terminating timer.
                mHfpDisconnectTimerTask = null;
                checkAndCancelDisconnectHfpTimer();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "hfp disconnect timer terminated.");
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mHfpDisconnectTimer or "
                        + "mHfpDisconnectTimerTask is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Not projection start operation. Not checking");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_NOT_PROJECTION_START);
        }
    }

    /**
     * @brief Starts a HFP disconnection timer of 10 seconds. Timer will be interrupted when a projection request is
     *        sending
     * @param connectionManagerId : connectionManagerId of disconnecting device
     * @param deviceId : BT address of disconnecting device
     */
    public synchronized void startHfpDisconnectTimer(int connectionManagerId, String deviceId) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_START_HFP_DISCONNECT_TIMER, connectionManagerId);
        checkAndCancelDisconnectHfpTimer();
        mHfpDisconnectTimerTask = new HfpDisconnectTimerTask(connectionManagerId, deviceId);
        mHfpDisconnectTimer = new Timer();
        mHfpDisconnectTimer.schedule(mHfpDisconnectTimerTask, DeviceServiceConstants.HFP_DISCONNECT_DELAY);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "timer started for "
                + DeviceServiceConstants.HFP_DISCONNECT_DELAY);
    }

    /**
     * @brief : Method to check and cancel disconnect hfp timer
     */
    private synchronized void checkAndCancelDisconnectHfpTimer() {
        if (mHfpDisconnectTimer != null) {
            mHfpDisconnectTimer.cancel();
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mHfpDisconnectTimer is null");
        }
    }

    /**
     * @brief Method used to clear projection requested list.
     */
    public void clearProjectionRequestedList() {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_MANGER_CLEAR_PROJECTION_REQUESTED_LIST);
        if (!mProjectionRequestOngoingDevices.isEmpty()) {
            mProjectionRequestOngoingDevices.clear();
        }
        if (!mProjectionRequestOngoingProfileMap.isEmpty()) {
            mProjectionRequestOngoingProfileMap.clear();
        }
    }

    /**
     * @brief Method used to process the pending wired projection.
     */
    public void processPendingWiredProjection() {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_MANGER_CHECK_PENDING_WIRED_PROJECTION);
        if (mPendingWiredDeviceInfoList != null && !mPendingWiredDeviceInfoList.isEmpty()) {
            Iterator<DeviceInformation> itrDeviceInfo = mPendingWiredDeviceInfoList.iterator();
            while (itrDeviceInfo.hasNext()) {
                DeviceInformation deviceInfo = itrDeviceInfo.next();
                //CACDF-113895 : Block lastMode, while TBM call is in progress
                if (!mConnectionManagerCallbacks.getIsECallInProgress()) {
                    requestProjectionDirectly(deviceInfo);
                } else {
                    mConnectionManagerCallbacks.setWiredDeviceInfoEcall(deviceInfo);
                }
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_MANGER_PROCESS_PENDING_WIRED_PROJECTION, deviceInfo.getName());
            }
            clearPendingWiredDeviceInfoList();
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "mPendingWiredDeviceInfoList is null or is empty");
        }
    }

    /**
     * @brief Clear pending wired device info list
     */
    public void clearPendingWiredDeviceInfoList() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "clearPendingWiredDeviceInfoList");
        mPendingWiredDeviceInfoList.clear();
    }

    /**
     * @brief Method check capability change for unknown device and proceed for projection.
     * @param btAddress : BT address that need to check in unknown capability list
     */
    private void checkUnknownDeviceCapabilityChange(String btAddress) {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CM_CHECK_UNKNOWN_DEVICE_CAPABILITY);
        if (mDeviceWithUnknownConnectionType != null && !mDeviceWithUnknownConnectionType.isEmpty()) {
            Iterator<DeviceInformation> itrDeviceInfo = mDeviceWithUnknownConnectionType.iterator();
            while (itrDeviceInfo.hasNext()) {
                DeviceInformation deviceInfo = itrDeviceInfo.next();
                if (deviceInfo != null) {
                    String deviceBtAddress = deviceInfo.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS);
                    if (deviceBtAddress != null && deviceBtAddress.equals(btAddress)) {
                        int connectionType = getConnectionType(deviceInfo);
                        if ((connectionType == DeviceServiceConstants.ConnectionType.BLUETOOTH)
                                && (isNewCapabilityFoundOrNewDevice(deviceInfo, connectionType))) {

                            mConnectionManagerCallbacks.onBluetoothDeviceCapabilitiesChanged(deviceInfo);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                    .CM_CAPABILITY_CHANGE_FOR_UNKNOWN_DEVICE, deviceInfo.getName());
                        }
                        itrDeviceInfo.remove();
                    }
                }

            }
        }
    }

    /**
     * @brief Method used to check if any projection request ongoing.
     * @return boolean : Status for the same.
     */
    public boolean isAnyProjectionRequestOngoing() {
        TraceLog.entryLog();
        boolean status = false;
        if (mProjectionRequestOngoingDevices != null
                && mProjectionRequestOngoingDevices
                .size() > DeviceServiceConstants.DEFAULT_ARRAY_INDEX) {
            status = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isAnyProjectionRequestOngoing status = " + status);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_IS_ANY_PROJECTION_RQST_ONGOING,
                status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check whether the operation is for stop projection
     * @param operation : projection operation type
     * @return true if it is ProjectionStopOperation
     */
    private boolean isProjectionStopOperation(int operation) {
        TraceLog.entryLog();
        boolean isProjectionStopOperation = false;
        switch (operation) {
            case DeviceServiceConstants.RequestAction.EV_STOP_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_WIFI_CARPLAY_FORCE:
            case DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE:
                isProjectionStopOperation = true;
                break;
            default:
                TraceLog.log(DeviceServiceConstants.TAG, CM_CASE_NOT_HNDLD);
                break;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_IS_PROJECTION_STOP,
                isProjectionStopOperation);
        TraceLog.exitLog();
        return isProjectionStopOperation;
    }

    /**
     * @brief Method used to get the carlife supported devices
     * @return List : carlife devices
     */
    public List<DeviceData> getCarLifeSupportedDevices() {
        TraceLog.entryLog();
        List<DeviceInformation> usbList = getUsbConnectedDevices();
        List<DeviceData> deviceDataList = new ArrayList<>();
        if (usbList != null && !usbList.isEmpty()) {
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_USB_CON_LIST_SIZE, usbList
                    .size());
            for (DeviceInformation deviceInformation : usbList) {
                Set<String> capabilities = deviceInformation.getCapabilities();
                if (capabilities != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_USB_CAP,
                            "capabilities" + capabilities);
                    int connectionManagerDevId = deviceInformation.getId();
                    String portType = getDevicePortType(connectionManagerDevId);
                    sLogUtility.info(DeviceManagerServiceLogIds.CM_PORT_TYPE,
                            portType);
                    //Carlife device is not needed to be added if portType is UNKNOWN
                    if (capabilities.contains(DeviceServiceConstants.Capability.CARLIFE)
                            && (!DeviceServiceConstants.USB_TYPE_UNKNOWN.equals(portType))) {
                        DeviceData deviceData = mConnectionManagerCallbacks
                                .getDeviceDataFromDevId(connectionManagerDevId);
                        if (deviceData != null) {
                            deviceDataList.add(deviceData);
                        } else {
                            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEV_DATA_NULL);
                            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceData null");
                        }
                    } else {
                        sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_NO_CARLIFE_CAP);
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "No carlife "
                                + "capabilities");
                    }
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_USB_CAP_NULL);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "capability list empty");
                }
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "usb list empty");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device List: " + deviceDataList);
        TraceLog.exitLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CARLIFE_CON_LIST_SIZE,
                deviceDataList.size());
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CARLIFE_CON_DEV_LIST,
                deviceDataList.toString());
        return deviceDataList;
    }

    /**
     * @brief Method used to get the wifi CP wife mode.
     * @return int : CP wifi mode.
     */
    public int getSupportedWifiMode() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getWifiCpWifiMode wifiModeListValue = " + mSupportedWifiMode);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_WIFI_MODE_VALUE, mSupportedWifiMode);
        TraceLog.exitLog();
        return mSupportedWifiMode;
    }

    /**
     * @brief Method used to set the current projection capability.
     * @param capabilitySet : set of capabilities currently available
     * @return String : Current Capability.
     */
    public String decideCurrentCapability(Set<String> capabilitySet) {
        TraceLog.entryLog();
        String capability = DeviceInformation.DeviceCapability.CAP_INVALID;
        TraceLog.exitLog();
        if (capabilitySet.contains(DeviceServiceConstants.Capability.ANDROID_AUTO)) {

            capability = DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;

        } else if (capabilitySet.contains(DeviceServiceConstants.Capability.CARPLAY)) {

            capability = DeviceInformation.DeviceCapability.CAP_CARPLAY;

        } else if (capabilitySet.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {

            capability = DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;

        } else if (capabilitySet.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)) {

            capability = DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

        } else {

            //do nothing
        }
        TraceLog.exitLog();
        return capability;
    }

    /**
     * @brief Method used to create clicked callback for projection request
     * @param connectionMangerDevId : connectionManagerId
     * @param profileType : profileType
     * @param finalStatus : final status.
     * @return IConnectionManagementServiceCallback : callback.
     */
    public IConnectionManagementServiceCallback createCallback(int connectionMangerDevId,
                                                               int profileType, int finalStatus) {
        TraceLog.entryLog();
        int operation = getRequestProjectionType(profileType, finalStatus,
                DeviceServiceConstants.ConnectionType.USB);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Clicked callBack triggered"
                + "connectionMangerDevId: " + connectionMangerDevId + "profileType: " + profileType
                + "finalStatus: " + finalStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_CLICKED_CALL_BACK_CREATED,
                new Integer[]{connectionMangerDevId, profileType, finalStatus});
        return new ClickedRequestProjectionCallback(connectionMangerDevId, profileType, operation,
                false);

    }

    /**
     * TimerTask for disconnecting HFP after delay
     */
    private class HfpDisconnectTimerTask extends TimerTask {

        /**
         * ConnectionManagerId of disconnecting device
         */
        private int mConnectionManagerId;

        /**
         * BT address of disconnecting device
         */
        private String mDeviceId;

        /**
         * @brief Constructor for HfpDisconnectTimerTask
         * @param connectionManagerId : ConnectionManagerId of disconnecting device
         * @param deviceId : BT address of disconnecting device
         */
        public HfpDisconnectTimerTask(int connectionManagerId, String deviceId) {
            mConnectionManagerId = connectionManagerId;
            this.mDeviceId = deviceId;
        }

        /**
         * @brief Disconnects HFP of device when timer triggers
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManagerId = [" + mConnectionManagerId
                    + "], mDeviceId = [" + mDeviceId + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_HFP_DISCONNECT_TIMER_TASK_RUN,
                    mConnectionManagerId);
            mConnectionPolicyManager.timerDisconnectHfp(mDeviceId);
        }
    }

    /**
     * Handles callback of click triggered projection requests
     */
    private class ClickedRequestProjectionCallback extends IConnectionManagementServiceCallback.Stub {

        /**
         * Connection manager id
         */
        private int mConnectionManagerId;

        /**
         * Profile type
         */
        private int mProfile;

        /**
         * Projection request operation type
         */
        private int mOperation;

        /**
         * Flag indicating connection attempt number
         */
        private boolean mSecondTimeConnection = false;

        /**
         * Projection request operation type
         */
        private int mLastOperation = DeviceServiceConstants.INVALID_LAST_OPERATION;

        /**
         * @brief Constructor of {@link ClickedRequestProjectionCallback}
         * @param connectionManagerId : Connection manager id
         * @param profile : Profile type of projection
         * @param recallProjectionRequest : returns true if failure status is 11 otherwise false
         */
        public ClickedRequestProjectionCallback(int connectionManagerId, int profile, int operation,
                                                boolean recallProjectionRequest) {
            TraceLog.entryLog();
            this.mConnectionManagerId = connectionManagerId;
            mProfile = profile;
            mOperation = operation;
            mProjectionRequestCalled = recallProjectionRequest;
            TraceLog.exitLog();
        }

        /**
         * @biref Invoked when projection request is completed
         * @param status : Status of projection
         * @throws RemoteException : throws RemoteException
         */
        @Override
        public void onFinish(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + mConnectionManagerId
                    + CM_STATUS + status + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_MANAGER_SERVICE_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_STATUS, "status: " + status);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_MANAGER_SERVICE_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_DEVICE_ID,
                    "mDeviceId: " + mConnectionManagerId);
            unSetProjectionRequestOngoingDevice(mConnectionManagerId);

            //update projection status
            checkAndUpdateProjectionConnectionStatus(mConnectionManagerId, status, mOperation);

            boolean requestProjectionCalled = false;
            int lastOperation = mOperation;
            // Fix added for add button not enabled case.
            if (mSecondTimeConnection) {
                lastOperation = mLastOperation;
            }
            boolean projectionStartOperation = isProjectionStartOperation(lastOperation);
            if (projectionStartOperation && mConnectionManagerCallbacks != null) {
                mConnectionManagerCallbacks.updateAddDeviceButtonState(true);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManager is null "
                        + "or isProjectionStartOperationsLogUtility is false");
            }
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CM_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_CL_SWITCH_INTENT_SEND,
                    mIsStartSwitchToClIntentSend);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CM Service clicked projection on finish "
                    + "mIsStartSwitchToClIntentSend " + mIsStartSwitchToClIntentSend);
            boolean isValidOperation = false;
            // Reset aapConnect and it backup values
            unsetAapConnectBackupValue(mConnectionManagerId, status);
            if (status != Constants.SUCCESS_STATUS) {
                if (status == DeviceServiceConstants.FAILURE_STATUS_IS_11) {
                    if (mOperation == DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE
                            || mOperation == DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE
                            || mOperation == DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE) {
                        isValidOperation = true;
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "invalid mOperation");
                        sLogUtility.info(DeviceManagerServiceLogIds.CM_INVALID_OPERATION);
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "operation ="
                            + mOperation + " mProjectionRequestCalled =" + mProjectionRequestCalled
                            + " isValidOperation =" + isValidOperation);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_MANAGER_SERVICE_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_OPERATION,
                            "mOperation: " + mOperation);
                    if (mOperation != DeviceServiceConstants.INVALID_OPERATION
                            && !mProjectionRequestCalled && isValidOperation) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "if failure status is 11 then requestProjectionByType");
                        HandlerThread handlerThread = new HandlerThread(DeviceServiceConstants
                                .REQUEST_PROJECTION_HANDLER_THREAD);
                        handlerThread.start();
                        Looper looper = handlerThread.getLooper();
                        Handler handler = new Handler(looper);
                        handler.postDelayed(() -> {
                            //CACDF-61589 - Fix for unwanted CL request.
                            DeviceInformation devInfo = getDeviceInfo(mConnectionManagerId);
                            if (isUsbConnectedDevice(devInfo)) {
                                mCarLifeRequestCount = mCarLifeRequestCount + DeviceServiceConstants.DEFAULT_VALUE_ONE;
                                sLogUtility.info(DeviceManagerServiceLogIds
                                                .CM_CL_REQUEST_COUNT,
                                        "mCarLifeRequestCount : " + mCarLifeRequestCount);
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                        "requesting CL projection after 3 seconds..");
                                sLogUtility.warn(DeviceManagerServiceLogIds.CM_CL_REQST_PRJN);
                                // Fix for CACDF-64206
                                // Carlife retry need to be called one more time
                                // if we received failure status 11 after first try
                                boolean recallProjectionRequest = false;
                                if (mCarLifeRequestCount == DeviceServiceConstants.DEFAULT_VALUE_TWO) {
                                    recallProjectionRequest = true;
                                    mCarLifeRequestCount = DeviceServiceConstants.DEFAULT_VALUE;
                                }
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                        "recallProjectionRequest -: " + recallProjectionRequest);
                                // CACDF-72222 : DM will ignore retry of CL start request
                                // if another projection is active.
                                if (!(mConnectionPolicyManager.isAnyProjectionActive()
                                        || isAnyProjectionRequestOngoing())) {
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "CL retry called");
                                    sLogUtility.info(DeviceManagerServiceLogIds.CM_CL_RETRY);
                                    IConnectionManagementServiceCallback callback = new
                                            ClickedRequestProjectionCallback(mConnectionManagerId, mProfile,
                                            mOperation, recallProjectionRequest);
                                    requestProjectionByType(mConnectionManagerId, mOperation, callback);
                                } else {
                                    mCarLifeRequestCount = DeviceServiceConstants.DEFAULT_VALUE;
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "Ignore CL retry since "
                                                    + "isAnyProjectionActive or isAnyProjectionRequestOngoing is true");
                                    sLogUtility.info(DeviceManagerServiceLogIds.CM_IGNORE_CL_RETRY);
                                    // CACAQ-13571 : If DM ignore CL retry
                                    // send STOP_SWITCH_TO_CL intent to DMM
                                    sendStopSwitchIntentToDmm();
                                }
                            } else {
                                if (mProfile == DeviceConstants.PROFILE_CAR_LIFE) {
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "CL Close Triggered");
                                    sLogUtility.info(DeviceManagerServiceLogIds.CM_CARLIFE_CLOSE_TRIGGERED);
                                    mCarLifeRequestCount = DeviceServiceConstants.DEFAULT_VALUE;
                                    // CACAQ-13571 : If onFinish status is 11 and Device is not in
                                    // USB connected device list send STOP_SWITCH_TO_CL intent to DMM
                                    sendStopSwitchIntentToDmm();
                                }
                                //CACDF-116829 : clear conn. progress and process pending profile of device
                                // if retry of projection request for usb device does not occur
                                mConnectionPolicyManager.handleProjectionRequestCallback(mConnectionManagerId,
                                        DeviceServiceConstants.FAILURE_STATUS_IS_11, mProfile);
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                        "Device not connected");
                                sLogUtility.warn(DeviceManagerServiceLogIds.CM_DEV_NOT_CONNECTED);
                            }
                        }, DeviceServiceConstants.THREE_SECOND_DELAY);
                        requestProjectionCalled = true;
                        mLastOperation = mOperation;
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "invalid operation");
                        sLogUtility.info(DeviceManagerServiceLogIds.CM_INVALID_OPERATION);
                        if (mProfile == DeviceConstants.PROFILE_CAR_LIFE) {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "CL Close Triggered");
                            sLogUtility.info(DeviceManagerServiceLogIds
                                    .CM_CARLIFE_CLOSE_TRIGGERED);
                            mCarLifeRequestCount = DeviceServiceConstants.DEFAULT_VALUE;
                            // CACAQ-13571 : After 2nd retry of CL start request
                            // if onFinish status is 11, send STOP_SWITCH_TO_CL intent to DMM
                            sendStopSwitchIntentToDmm();
                        }
                        sLogUtility.warn(DeviceManagerServiceLogIds.CM_OF_INVALID_OPERATION);
                    }


                } else {
                    if (mProfile == DeviceConstants.PROFILE_CAR_LIFE) {
                        mCarLifeRequestCount = DeviceServiceConstants.DEFAULT_VALUE;
                        // CACAQ-13571 : If onFinish failed status is not 11
                        // send STOP_SWITCH_TO_CL intent to DMM
                        sendStopSwitchIntentToDmm();
                    }
                    if (mSecondTimeConnection) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Second time connection of"
                                + " projection " + mSecondTimeConnection);
                        //This popup need to trigger only if ignition status is ON
                        if (!mConnectionPolicyManager.isAnyProjectionRequestProcessingInQueue()
                                && mConnectionPolicyManager.isIgnitionStatusOn()) {
                            prepareProjectionUnavailablePopup(mConnectionManagerId, mProfile);
                        } else {
                            sLogUtility.info(DeviceManagerServiceLogIds.CM_NO_PRJN_RQST_ONGOING);
                        }
                        mSecondTimeConnection = false;
                    } else {
                        DeviceInformation deviceInformation = null;
                        if (mCmsManager != null) {
                            deviceInformation = mCmsManager.getDeviceInformation(mConnectionManagerId);
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mCmsManager is null");
                        }
                        if (deviceInformation != null) {
                            Set<String> capabilities = deviceInformation.getCapabilities();
                            if (capabilities != null) {
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_CAPABILITIES
                                        + capabilities + "]");
                                int operation = DeviceServiceConstants.INVALID_OPERATION;

                                if (mProfile == DeviceConstants.PROFILE_ANDROID_AUTO
                                        && capabilities.contains(DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO)) {
                                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE;
                                } else if (mProfile == DeviceConstants.PROFILE_CAR_PLAY
                                        && capabilities.contains(DeviceServiceConstants.Capability.WIFI_CARPLAY)) {
                                    operation = DeviceServiceConstants.RequestAction.EV_START_WIFI_CARPLAY_FORCE;
                                } else {
                                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                            "invalid " + "profile = " + mProfile
                                                    + " or capabilities does not contain profile");
                                }
                                if (operation != DeviceServiceConstants.INVALID_OPERATION
                                        && mOperation != DeviceServiceConstants.INVALID_OPERATION
                                        && mOperation != operation) {
                                    mSecondTimeConnection = true;
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "set second time connection true");
                                    // CACSS-12771: Send additional parameters for wireless AA Connection
                                    if (operation
                                            == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE) {
                                        createRequestReason(mConnectionManagerId,
                                                DeviceServiceConstants.RequestReason.USER_REQUEST);
                                    } else if (operation
                                            == DeviceServiceConstants.RequestAction.EV_START_WIFI_ANDROID_AUTO_AUTO) {
                                        createRequestReason(mConnectionManagerId,
                                                DeviceServiceConstants.RequestReason.AUTO_LAUNCH);
                                    } else {
                                        sLogUtility.info(DeviceManagerServiceLogIds.CM_IS_NOT_WIFI_AA);
                                    }
                                    requestProjectionByType(mConnectionManagerId, operation, this);
                                    requestProjectionCalled = true;
                                    mLastOperation = operation;
                                } else {
                                    //This popup need to trigger only if ignition status is ON
                                    if (!mConnectionPolicyManager.isAnyProjectionRequestProcessingInQueue()
                                            && mConnectionPolicyManager.isIgnitionStatusOn()) {
                                        prepareProjectionUnavailablePopup(mConnectionManagerId,
                                                mProfile);
                                    } else {
                                        sLogUtility.info(DeviceManagerServiceLogIds
                                                .CM_NO_PRJN_RQST_ONGOING);
                                    }
                                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                            "invalid operation");
                                }
                            } else {
                                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                                        CM_CAP_NULL);
                            }
                        } else {
                            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, DEVICE_INFORMATION_IS_NULL);
                        }
                    }
                }
            } else {
                //When carlife projection onFinish receives, HMI should close the carlife activity.
                if (mProfile == DeviceConstants.PROFILE_CAR_LIFE) {
                    mConnectionPolicyManager.sendCarLifeRequestProjectionStatusToHmi();
                    mCarLifeRequestCount = DeviceServiceConstants.DEFAULT_VALUE;
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "success status");
                if (mOperation == DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE) {
                    mIsStartSwitchToClIntentSend = false;
                }
            }
            if (!requestProjectionCalled) {
                //For getting the projection type.
                String type = DeviceServiceConstants.ProjectionType.WIRELESS;
                if ((mLastOperation > DeviceServiceConstants.INVALID_LAST_OPERATION
                        && isWiredOperation(mLastOperation))
                        || (mOperation > DeviceServiceConstants.INVALID_OPERATION
                        && isWiredOperation(mOperation))) {
                    type = DeviceServiceConstants.ProjectionType.WIRED;
                }
                if (status == Constants.SUCCESS_STATUS) {
                    // CACDF-128185 : active capability should notify to HMI before connection update.
                    notifyActiveProjectionModeCapabilitiesChanged(mConnectionManagerId, status, type);
                }
                mConnectionPolicyManager.handleProjectionRequestCallback(mConnectionManagerId, status, mProfile);
                // remove temporary device if projection request failed
                if (status != Constants.SUCCESS_STATUS) {
                    removeTempDeviceAfterWiredRequestFailure(mConnectionManagerId, mOperation);
                } else {
                    // Ignore for success case
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief If #requestProjection is failed, aapConnect value in DeviceInformation should be reset to original
         *        value from DM side. Along with this, The backup value in DM should be cleared regardless of request
         *        status.
         * @param deviceId : CMS Id of device
         * @param status : status of #requestProjection
         */
        private void unsetAapConnectBackupValue(int deviceId, int status) {
            // If AppDrawer request was failed, restore aapConnect value to original value
            if (!DeviceServiceConstants.AAP_CONNECT_DEFAULT_VALUE.equals(mAapConnectValueBackup)
                    && mCmsManager != null && status != Constants.SUCCESS_STATUS) {
                setExtraDataToCms(deviceId, DeviceServiceConstants.KEY_AAP_CONNECT, mAapConnectValueBackup);
            } else {
                // If requestProjection is success, do not change aapConnect value
            }
            // Reset backup variable after use
            mAapConnectValueBackup = DeviceServiceConstants.AAP_CONNECT_DEFAULT_VALUE;
        }
    }

    /**
     * @brief Remove temporary device when projection request fails
     * @param deviceId : Integer Id of device
     * @param operation : Operation of #requestProjection
     */
    private void removeTempDeviceAfterWiredRequestFailure(int deviceId, int operation) {
        if (mConnectionPolicyManager != null) {
            DeviceData deviceData = mConnectionPolicyManager.getDeviceDataFromDevId(deviceId);
            boolean isWiredRequest = (operation == DeviceServiceConstants.RequestAction.EV_START_ANDROID_AUTO_FORCE
                    || operation == DeviceServiceConstants.RequestAction.EV_START_CARPLAY_FORCE);
            if (deviceData != null) {
                //CACDF-149077:Remove the device(max + 1 device) if CP request failed
                if ((DeviceUtility.isTempDevice(deviceData) && isWiredRequest)
                        || deviceData.getCpProjectionRequestCalledMaxDevice()) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CM_REMOVE_DEVICE, deviceId);
                    mConnectionPolicyManager.removeDevice(deviceData.getDeviceId());
                } else {
                    // ignore normal devices
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.CM_DEVICE_DATA_NULL);
            }
        } else {
            // Ignore if mConnectionPolicyManager is null
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_REMOVE_TEMP_DEVICE, LOG_NULL_CPM);
        }
    }

    /**
     * @brief Method used to update projection connection status.
     * @param connectionManagerId : device id
     * @param onFinishStatus      : projection onFinish status.
     * @param operation           : projection operation.
     */
    public void checkAndUpdateProjectionConnectionStatus(int connectionManagerId, int onFinishStatus,
                                                          int operation) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "checkAndUpdateProjectionConnectionStatus connectionManagerId -  "
                        + connectionManagerId + "onFinishStatus - " + onFinishStatus
                        + "operation - " + operation);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_UPDATE_PRJN_STATUS,
                new Integer[]{connectionManagerId, onFinishStatus, operation});

        boolean isProjectionStopOperation = isProjectionStopOperation(operation);
        int profileType = getProfileFromAction(operation);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "checkAndUpdateProjectionConnectionStatus isProjectionStopOperation -  "
                        + isProjectionStopOperation + "profileType - " + profileType);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_UPDATE_PRJN_TYPE, profileType);
        sLogUtility.info(DeviceManagerServiceLogIds.CM_UPDATE_PRJN_STOP_OPRN,
                isProjectionStopOperation);

        DeviceData deviceData = mConnectionPolicyManager.getDeviceDataFromDevId(connectionManagerId);
        if (deviceData != null && profileType != DeviceServiceConstants.INVALID_PROFILE_TYPE) {
            // CACAQ-19008 : Remove connecting... text after getting projection status.
            deviceData.setProfileConnectingTextShowStaus(profileType, false);
            if (isProjectionStopOperation) {
                if (onFinishStatus == Constants.SUCCESS_STATUS) {
                    //Do nothing. Status will be updated according to changedDeviceStatus.
                } else {
                    boolean isProjectionActive = isProjectionActiveForDevice(connectionManagerId);
                    if (isProjectionActive) {
                        mConnectionPolicyManager.setConnectionStateAndNotify(profileType, deviceData,
                                DeviceConstants.ConnectionState.CONNECTED,
                                deviceData.getDeviceId());
                    } else {
                        mConnectionPolicyManager.setConnectionStateAndNotify(profileType, deviceData,
                                DeviceConstants.ConnectionState.DISCONNECTED,
                                deviceData.getDeviceId());
                    }
                }
            } else {
                if (onFinishStatus == Constants.SUCCESS_STATUS) {
                    //Do nothing. Status will be updated according to changedDeviceStatus.
                } else {
                    mConnectionPolicyManager.setConnectionStateAndNotify(profileType, deviceData,
                            DeviceConstants.ConnectionState.DISCONNECTED,
                            deviceData.getDeviceId());
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "checkAndUpdateProjectionConnectionStatus deviceData null");
            sLogUtility.info(DeviceManagerServiceLogIds.CM_UPDATE_PRJN_DEV_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Callback class to receive ConnectionManagerServiceCallbacks.
     */
    public class ConnectionManagerServiceCallback extends IConnectionManagementServiceCallback.Stub {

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
        public ConnectionManagerServiceCallback(int deviceId, int action) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + deviceId
                    + "], action = [" + action + "]");

            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_CON_MGR_SRVCCALLBACK_CONSTRUCT_ARG_DEVID_ACTION,
                    new Integer[]{deviceId, action},
                    "DeviceManagerSRVC ConnectionMGR ConnectionManagerServiceCallback construct arg deviceId : "
                            + deviceId + ", action : " + action);

            this.mDeviceId = deviceId;
            this.mAction = action;
            TraceLog.exitLog();
        }

        /**
         * @brief Method invoked when Projection process finishes.
         * @param status : Type of Projection operation performed
         * @throws RemoteException : throws RemoteException
         */
        @Override
        public void onFinish(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CM_DEVICE_ID + mDeviceId
                    + CM_STATUS + status + "]");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_MANAGER_SERVICE_CALL_BACK_NORMAL_PROJECTION_ON_FINISH_STATUS, "status: " + status);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_MANAGER_SERVICE_CALL_BACK_NORMAL_PROJECTION_ON_FINISH_DEVICE_ID,
                    "mDeviceId: " + mDeviceId);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Projection onFinish status "
                    + status + " DeviceId " + mDeviceId);

            //When carlife projection onFinish receives, HMI should close the carlife activity.
            //onFinish status 11 and 1 will be ignored. Notification will be send if status is 0.
            if ((mAction == DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE
                    || mAction == DeviceServiceConstants.RequestAction.EV_START_CARLIFE_FORCE)
                    && status == DeviceServiceConstants.REASON_ZERO) {
                mConnectionPolicyManager.sendCarLifeRequestProjectionStatusToHmi();
            }

            //update projection status
            checkAndUpdateProjectionConnectionStatus(mDeviceId, status, mAction);

            unSetProjectionRequestOngoingDevice(mDeviceId);
            if (mAction == DeviceServiceConstants.RequestAction.EV_START_MTP_FORCE
                    || mAction == DeviceServiceConstants.RequestAction.EV_STOP_MTP_FORCE) {
                // Ignore callback for MTP requests
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "#onFinish ignored for MTP request");
                sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_MANAGER_SERVICE_CALL_BACK_ON_FINISH_IGNORED_MTP);
            } else {
                // Handle callback for non MTP requests
                String type = getCurrentProjectionType(mAction);
                if (status == Constants.SUCCESS_STATUS) {
                    // CACDF-128185 : active capability should notify to HMI before connection update.
                    notifyActiveProjectionModeCapabilitiesChanged(mDeviceId, status, type);
                }
                boolean projectionStartOperation = isProjectionStartOperation(mAction);
                if (projectionStartOperation && mConnectionManagerCallbacks != null) {
                    mConnectionManagerCallbacks.updateAddDeviceButtonState(true);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManager is null "
                            + "or isProjectionStartOperation is false");
                }
            }

            if (mConnectionManagerCallbacks != null && (mConnectionPolicyManager.isStopProjectionRequest(mAction))) {
                DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(mDeviceId);
                if (deviceData != null) {
                    mConnectionPolicyManager.clearConnectionProgressValue(deviceData.getDeviceId(), mDeviceId);
                }

                if (mAction != DeviceServiceConstants.RequestAction.EV_STOP_CARLIFE_FORCE
                        && status != Constants.SUCCESS_STATUS
                        && deviceData != null) {
                    // CACDF-151470 : Remove HFP and A2DP connection request in queue,
                    // if projection stop request is failed.
                    mConnectionPolicyManager.handleHfpBtsaRequestsInQueue(deviceData
                            .getDeviceId());
                }

                /*CACDF-147402,FRCR-1424:Fix for Switch Projection not happened
                  Device data is getting null when type 2 device is removed in
                  notifyActiveProjectionModeCapabilitiesChanged
                 */
                if (mConnectionPolicyManager.isUserClickedProjectionEnabled()) {
                    // CACAQ-13571 : Check whether DM need to send STOP_SWITCH_TO_CL intent to DMM
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .CONNECTION_MANAGER_PROJECTION_ON_FINISH_STATUS_CL_SWITCH_INTENT_SEND,
                            mIsStartSwitchToClIntentSend);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onFinish "
                            + "mIsStartSwitchToClIntentSend " + mIsStartSwitchToClIntentSend);
                    if (status != Constants.SUCCESS_STATUS
                            && mAction == DeviceServiceConstants.RequestAction.EV_STOP_CARPLAY_FORCE) {
                        sendStopSwitchIntentToDmm();
                    }
                    mConnectionPolicyManager.checkPendingUserProjectionRequests();
                } else {
                    if (deviceData != null) {
                        mConnectionPolicyManager
                                .processPendingItemsIfAny(getProfileFromAction(mAction),
                                        DeviceConstants.ConnectionState.DISCONNECTED, deviceData
                                                .getDeviceId());
                    }
                }
            } else {
                mConnectionPolicyManager.handleProjectionRequestCallback(mDeviceId,
                        status, getProfileFromAction(mAction));
            }
            if (status != Constants.SUCCESS_STATUS) {
                removeTempDeviceAfterWiredRequestFailure(mDeviceId, mAction);
            } else {
                // ignore success status
            }
            TraceLog.exitLog();
        }

    }

    /**
     * @brief Wrapper class for calling #createRequestReason
     * @param deviceId : CMS ID of device
     * @param value : value of set
     */
    public void createRequestReason(int deviceId, String value) {
        String params = deviceId + DeviceServiceConstants.COMMA + value;
        sLogUtility.info(DeviceManagerServiceLogIds.CM_CREATED_REQUEST_REASON, params);
        mRequestReasonMap.put(deviceId, value);
    }

    /**
     * @brief Wrapper class for calling #setRequestReason API to CMS
     * @param deviceId : CMS ID of device
     * @param isReset : to reset the value send to CMS
     */
    private void setRequestReason(int deviceId, boolean isReset) {
        if (mRequestReasonMap.containsKey(deviceId)) {
            String key = DeviceServiceConstants.START_REQUEST_REASON_TO_MD_KEY;
            String value = mConnectionPolicyManager.getIsWifiAaProjectionRequestFromMd()
                    ? DeviceServiceConstants.RequestReason.DEFAULT_REASON : mRequestReasonMap.get(deviceId);
            mIsStartRequestReasonToMdSend = !isReset;
            setExtraDataToCms(deviceId, key, isReset
                    ? DeviceServiceConstants.RequestReason.DEFAULT_REASON : value);
            if (isReset) {
                mRequestReasonMap.remove(deviceId);
            }
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.CM_REQUEST_REASON_MAP_KEY_NOT_FOUND, deviceId);
        }
    }

    /**
     * @brief Wrapper class for calling #setDeviceExtraData API to CMS
     * @param deviceId : CMS Id of device
     * @param key : key containing value
     * @param value : value to set
     */
    public void setExtraDataToCms(int deviceId, String key, String value) {
        if (mCmsManager != null) {
            String params = deviceId + DeviceServiceConstants.COMMA + key + DeviceServiceConstants.COMMA + value;
            sLogUtility.info(DeviceManagerServiceLogIds.CM_SET_EXTRA_DATA_TO_CMS, params);
            mCmsManager.setDeviceExtraData(deviceId, key, value);
        } else {
            // mCmsManager is null
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_SET_EXTRA_DATA_TO_CMS, CM_DEVICE_DATA_NULL);
        }
    }

    /**
     * @brief Method used to get the current projection type
     * @param action : Current projection Action.
     * @return String : Projection type.
     */
    public String getCurrentProjectionType(int action) {
        String type = DeviceServiceConstants.ProjectionType.WIRELESS;
        if (isWiredOperation(action)) {
            type = DeviceServiceConstants.ProjectionType.WIRED;
        }
        return type;
    }

    /**
     * @brief Method to get active projection device id
     * @return String : device id of the active projection device will be returned.
     */
    public String getActiveProjectionDeviceId() {
        TraceLog.entryLog();
        String deviceId = DeviceServiceConstants.STRING_EMPTY;
        List<DeviceInformation> activeList = getActiveProjectionList();
        if (activeList != null && activeList.size()
                >= DeviceServiceConstants.CONST_MIN_ACTIVE_PROJECTION_COUNT) {
            for (DeviceInformation deviceInformation : activeList) {
                DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(
                        deviceInformation.getId());
                if (deviceData != null && deviceData.getDeviceId() != null) {
                    deviceId = deviceData.getDeviceId();
                }
            }
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getProjectionActiveDeviceId "
                + CM_DEVICE_ID + deviceId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.PP_PROJ_ACTIVE_DIV_ID, deviceId);
        return deviceId;
    }

    /**
     * @brief Method to request projection for wired cases
     * @param deviceId : Address of a device
     * @param deviceInfo : Instance of DeviceInformation.
     */
    public void requestProjectionWired(int deviceId, DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "requestProjectionWired called");
        addDeviceInfoToDb(deviceInfo);
        //CACAQ-6363
        if (mConnectionManagerCallbacks != null
                && !LastModeTimer.getInstance().isLastModeTimerExpired()) {
            boolean lastModeStatus = mConnectionPolicyManager.isLastModeDevice(deviceId);
            //check last mode device capability received
            if (lastModeStatus) {
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_CONNECTION_MANAGER_IS_LAST_MODE_DEVICE);
                LastModeTimer.getInstance().setIsLastModeDeviceCapReceived(true);
                //If not sleep/standby proceed last mode
                if (!mConnectionPolicyManager.isSystemSleepOrStandby()) {
                    LastModeTimer.getInstance().cancelTimer();
                    mConnectionPolicyManager.checkUsbConnectionStatusProjection();
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_IS_SLEEP_STANDBY);
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_CONNECTION_MANAGER_IS_LAST_MODE_STATUS_FALSE);
                mPendingWiredDeviceInfoList.add(deviceInfo);
            }
        } else if (mConnectionPolicyManager.getIsECallInProgress()) {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_CONNECTION_MANAGER_IS_E_CALL_PROGRESS);
            // As per CACACQ-8644, block wired projection during TBM call and start after call ends.
            mConnectionPolicyManager.setWiredDeviceInfoEcall(deviceInfo);
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION_DIRECTLY);
            if (mConnectionManagerCallbacks != null) {
                DeviceData deviceData = mConnectionManagerCallbacks.getDeviceDataFromDevId(deviceId);
                // FRCR-1073:For AA,notifying DMM to launch projection when connected
                if (deviceData != null
                        && DeviceUtility.getProjectionProfile(deviceData)
                        == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_PROFILE_AA);
                    // This value is used in checkShouldLaunchProjectionKey method
                    // to set value of 'aapConnect' to true in DeviceInformation.ExtraData
                    // so that DMM can launch the projection when connected
                    deviceData.setShouldLaunchProjection(true);
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_PROFILE_NOT_AA);
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_CONNECTION_MANAGER_CALLBACK_NULL);
            }
            requestProjectionDirectly(deviceInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send projection Stop Switch intent to DMM
     */
    private void sendStopSwitchIntentToDmm() {
        if (mIsStartSwitchToClIntentSend) {
            mIsStartSwitchToClIntentSend = false;
            mConnectionPolicyManager.sendSwitchIntentToDmm(DeviceServiceConstants.INTENT_ACTION_STOP_SWITCH_TO_CL);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mIsStartSwitchToClIntentSend is false");
        }
    }

    /**
     * @brief Checks if AA projection request is ongoing for device
     * @param connectionManagerId : Connection manager Id of device
     * @return true if AA projection request is ongoing for device
     */
    public boolean isAaProjectionRequestOngoing(int connectionManagerId) {
        TraceLog.entryLog();
        boolean isAaProjectionRequestOngoing = false;
        if (mProjectionRequestOngoingProfileMap.containsKey(connectionManagerId)
                && mProjectionRequestOngoingProfileMap.get(connectionManagerId)
                == DeviceConstants.PROFILE_ANDROID_AUTO) {
            isAaProjectionRequestOngoing = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isAAProjectionRequestOngoing = ["
                + isAaProjectionRequestOngoing + "]" + " connectionManagerId = " + connectionManagerId);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_MANAGER_IS_AA_PROJECTION_REQUEST_ONGOING, isAaProjectionRequestOngoing);
        TraceLog.exitLog();
        return isAaProjectionRequestOngoing;
    }

    /**
     * @brief Method to get status of wired CP requested during max device case
     * @return boolean:true,if CP wired projection requested during max device case
     */
    public boolean getCpProjectionRequestCalledMaxDevice() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CM_GET_CP_PROJECTION_REQUEST_MAX_DEVICE, mCpProjectionRequestCalledMaxDevice);
        TraceLog.exitLog();
        return mCpProjectionRequestCalledMaxDevice;
    }

    /**
     * @brief Method to set status of wired CP requested during max device case
     * @param isCpProjectionRequestCalled : true,if CP wired projection requested during max device case
     */
    public void setCpProjectionRequestCalledMaxDevice(boolean isCpProjectionRequestCalled) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CM_SET_CP_PROJECTION_REQUEST_MAX_DEVICE, isCpProjectionRequestCalled);
        this.mCpProjectionRequestCalledMaxDevice = isCpProjectionRequestCalled;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show max device paired popup
     * @param deviceId : Device Id of newly connected device
     * @return boolean : true if popup shown
     */
    public boolean showMaxDevicePairedPopup(String deviceId) {
        TraceLog.entryLog();
        boolean isShown = false;
        sLogUtility.info(DeviceManagerServiceLogIds.CM_SHOW_MAX_DEVICE_POPUP, deviceId);
        String leastUsedDevice = mConnectionPolicyManager.getLeastUsedDevice();
        DeviceData leastUsedDeviceData = mConnectionPolicyManager
                .getDeviceData(leastUsedDevice);
        if (leastUsedDeviceData != null) {
            isShown = true;
            String leastUsedDeviceName = leastUsedDeviceData.getDeviceName();
            String leastUsedDeviceId = leastUsedDeviceData.getDeviceId();
            mConnectionPolicyManager.sendMaxPairedDevicePopup(leastUsedDeviceName,
                    leastUsedDeviceId, deviceId, true);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CM_LEAST_USED_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
        return isShown;
    }

    /**
     * @brief Method to check if Max. device is paired and request popup
     * @param deviceInfo : Instance of DeviceInformation
     * @param deviceId : device Id of newly connected device
     * @return boolean : true if maximum no of devices are paired to HU
     */
    public boolean checkIfMaxPaired(DeviceInformation deviceInfo, int deviceId) {
        TraceLog.entryLog();
        String leastUsedDevice = mConnectionPolicyManager.getLeastUsedDevice();
        TraceLog.exitLog();
        return mConnectionPolicyManager.checkIfMaxPaired(deviceInfo, deviceId, leastUsedDevice);
    }
}
