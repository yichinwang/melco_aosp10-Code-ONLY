/**
 * @file        PbapConnectionManager.java
 * @brief       Class handles PBAP connetcion functionality
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothPbapClient;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceUtility;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PbapDownloadState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Class used to handle PBAP connection functionality
 */
public class PbapConnectionManager {

    /**
     * Constant for repeating literal 'connect() called'.
     */
    private static final String PBAPCM_CONN_CALL = "connect() called";

    /**
     * Constant for repeating literal 'disconnect() called'.
     */
    private static final String PBAPCM_DISCONN_CALL = "disconnect() called";

    /**
     * Constant for repeating literal 'Invalid download state'.
     */
    private static final String PBAPCM_INV_DL_STATE = "Invalid download state";

    /**
     * Constant for repeating literal 'Unhandled type'.
     */
    private static final String PBAPCM_UNHNDLD_TYPE = "Unhandled type";

    /**
     * Constant for repeating literal 'Invalid Value'.
     */
    private static final String PBAPCM_INV_VALUE = "Invalid Value";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Application context instance
     */
    private final Context mContext;
    /**
     * Receiver object for listening PBAP events
     */
    private final PbapEventReceiver mPbapEventReceiver;
    /**
     * Handler instance to handle broadcast messages from PbapEventReceiver
     */
    private final PbapEventHandler mPbapEventHandler;
    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IDeviceConnectionStatus mDeviceConnectionListener;
    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IProfileConnectionStatus mProfileConnectionListener;

    /**
     * Map of BluetoothDevice instance to store PBAP profile connected devices
     */
    private final HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
    /**
     * Instance to store PBAP profile proxy object
     */
    private Object mPbapProfileProxy;
    /**
     * Instance of bluetooth profile
     */
    private BluetoothProfile mBluetoothProfile;
    /**
     * Instance to save PBAP connection status
     */
    private int mDeviceConnectionStatus = DeviceConstants.ConnectionState.DISCONNECTED;

    /**
     * Map to store the status of user requested pbap connection
     */
    private Map<String, Map<Integer, String>> mUserRequestedMapWithDevId = new HashMap<>();

    /**
     * ArrayList used to save devices in PBAP connected map
     */
    private ArrayList<String> mPbapConnectionMapTriggeredFromDm = new ArrayList<>();

    /**
     * @brief Constructor
     * @param context : Application context instance
     * @param deviceConnectionListener : Listener object for transferring profile connection status
     */
    public PbapConnectionManager(Context context,
                                 IDeviceConnectionStatus deviceConnectionListener,
                                 IProfileConnectionStatus profileConnectionStatus) {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        mDeviceConnectionListener = deviceConnectionListener;
        mProfileConnectionListener = profileConnectionStatus;
        mPbapEventReceiver = new PbapEventReceiver();
        mPbapEventHandler = new PbapEventHandler(this);
        getProfileProxy();
        registerReceiver();

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to connect PBAP profile
     * @param device : Bluetooth device object, which needs to be connected
     */
    public void connect(BluetoothDevice device) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PBAPCM_CONN_CALL);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECT_CALLED,
                PBAPCM_CONN_CALL, PBAPCM_CONN_CALL);
        addDeviceFromPbapMap(device.getAddress());
        new Thread(() -> {
            if (mPbapProfileProxy != null && device != null) {
                try {
                    Object value = mPbapProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_CONNECT,
                            BluetoothDevice.class)
                            .invoke(mPbapProfileProxy, device);
                    Boolean connectionStatus = (Boolean) value;
                    if (connectionStatus != null) {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connect() called, Status - "
                                + connectionStatus);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECT_CALLED_IN_THREAD,
                                "connect() called inThread", "connect() called inThread, Status -"
                                        + connectionStatus.toString());
                        if (!connectionStatus) {
                            if (setPhonebookAccessPermission(device)) {
                                mPbapProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_CONNECT,
                                        BluetoothDevice.class)
                                        .invoke(mPbapProfileProxy, device);
                            } else {
                                setPhonebookAccessPermission(device);
                                mPbapProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_CONNECT,
                                        BluetoothDevice.class)
                                        .invoke(mPbapProfileProxy, device);
                            }

                        }
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "connectionStatus is null");
                        sLogUtility.warn(DeviceManagerServiceLogIds.PBAPCM_CONNECT_CONNECTION_STATUS_NULL);
                    }

                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    TraceLog.exceptionLog("Exception in PBAP profile connect()", e);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECT_CALLED_EXCEPTION,
                            e.getMessage(),
                            "Exception in PBAP profile connect()" + e.getMessage());
                }
            }
        }).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disconnect PBAP profile
     * @param device : Bluetooth device object, which needs to be disconnected
     */
    public void disconnect(BluetoothDevice device) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PBAPCM_DISCONN_CALL);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DISCONNECT_CALLED,
                PBAPCM_DISCONN_CALL, PBAPCM_DISCONN_CALL);
        removeDeviceFromPbapMap(device.getAddress());
        new Thread(() -> {
            if (mPbapProfileProxy != null && device != null) {
                try {
                    mPbapProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_DISCONNECT,
                            BluetoothDevice.class).invoke(mPbapProfileProxy, device);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PBAPCM_DISCONN_CALL);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DISCONNECT_CALLED_IN_THREAD,
                            "disconnect() called inThread", "disconnect() called inThread");
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    TraceLog.exceptionLog("Exception in PBAP profile disconnect()", e);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DISCONNECT_CALLED_EXCEPTION,
                            e.getMessage(),
                            "Exception in PBAP profile disconnect()" + e.getMessage());
                }
            }
        }).start();
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to provide Phonebook access permission to our application
     * @param device : Bluetooth device object, which needs Phonebook access permission
     * @return boolean : True if setPhonebookAccessPermission is success, else false
     */
    public boolean setPhonebookAccessPermission(BluetoothDevice device) {
        TraceLog.entryLog();
        boolean status = false;
        if (device != null) {
            if (mPbapProfileProxy != null) {
                try {
                    Object value = mPbapProfileProxy.getClass().getMethod("setPriority",
                            BluetoothDevice.class, int.class).invoke(mPbapProfileProxy, device, 100);
                    status = (Boolean) value;
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " setPriority () called - "
                            + status);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SET_PRIORITY_CALLED_IN_THREAD,
                            "setPriority() called inThread", "setPriority() called inThread - "
                                    + status);
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    TraceLog.exceptionLog("Exception in PBAP profile setPriority ()", e);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SET_PRIORITY_CALLED_EXCEPTION,
                            e.getMessage(),
                            "Exception in PBAP profile setPriority()" + e.getMessage());
                }
            }

            try {
                device.getClass().getMethod(DeviceServiceConstants.METHOD_SET_PHONEBOOK_ACCESS_PERMISSION,
                        int.class).invoke(device, DeviceServiceConstants.ACCESS_ALLOWED);
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                TraceLog.exceptionLog("Exception in setPhonebookAccessPermission()", e);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SET_PHONEBOOK_ACCESS_PERMISSION_EXCEPTION,
                        e.getMessage(),
                        "Exception in setPhonebookAccessPermission()" + e.getMessage());
            }


            TraceLog.exitLog();
        }
        return status;
    }

    /**
     * @brief Function used to get connected PBAP device
     * @return List&lt;BluetoothDevice&gt; : Connected BluetoothDevice list
     */
    public List<BluetoothDevice> getConnectedDeviceList() {
        TraceLog.entryLog();

        List<BluetoothDevice> deviceList = new ArrayList<>(mConnectedDeviceMap.values());

        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Function used to check and update the current Pbap status from
     *        BluetoothPbapClient service.
     */
    public void updatePbapProfilesCurrentStatus() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices;
        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();
            if (connectedDevices != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevices : " + connectedDevices);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE,
                        connectedDevices.size(),
                        "Device connectedDevices.size() : " + connectedDevices.size());

                List<BluetoothDevice> connectedDevicesListFromMap = getConnectedDeviceList();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevicesListFromMap : " + connectedDevicesListFromMap);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP,
                        connectedDevicesListFromMap.size(),
                        "Device connectedDevices.size() : "
                                + connectedDevicesListFromMap.size());
                if (connectedDevices.isEmpty() && !connectedDevicesListFromMap.isEmpty()) {
                    for (BluetoothDevice device : connectedDevicesListFromMap) {
                        updateConnectedDeviceMap(DeviceConstants.ConnectionState.DISCONNECTED, device);
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_PBAP,
                                DeviceConstants.ConnectionState.DISCONNECTED, device.getAddress());
                    }
                } else {
                    // Do nothing
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.PBAPCM_UPPCS_CONNECTED_DEVICES_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.PBAPCM_UPPCS_BLUETOOTH_PROFILE_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove a device from connected device map
     * @param bluetoothDevice : Bluetooth device instance
     */
    public void removeDeviceFromMap(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        mConnectedDeviceMap.remove(bluetoothDevice.getAddress());
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to updated HFP profile connected device list
     *          based on its connection state
     * @param state : Current connection state of HFP profile
     * @param device : Bluetooth device object
     */
    private void updateConnectedDeviceMap(int state, BluetoothDevice device) {
        TraceLog.entryLog();

        if (device != null) {

            if (state == DeviceConstants.ConnectionState.CONNECTED) {
                mConnectedDeviceMap.put(device.getAddress(), device);
            } else {
                mConnectedDeviceMap.remove(device.getAddress());
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the PBAP connected BluetoothDevice list from BT stack
     * @return List&lt;BluetoothDevice&gt; : List of BluetoothDevice objects
     */
    public List<BluetoothDevice> initializeConnectedDeviceList() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices = null;
        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();
            if (connectedDevices != null && !connectedDevices.isEmpty()) {
                mDeviceConnectionStatus = DeviceConstants.ConnectionState.CONNECTED;
                for (BluetoothDevice device : connectedDevices) {
                    if (mDeviceConnectionListener.isDeviceProfileEnabled(device.getAddress(),
                            DeviceConstants.PROFILE_HFP)
                            && !mDeviceConnectionListener.isChargeOnlyModeEnabled(device.getAddress())) {
                        mConnectedDeviceMap.put(device.getAddress(), device);
                        mProfileConnectionListener
                                .onProfileStatusChanged(DeviceConstants.PROFILE_PBAP,
                                        BluetoothProfile.STATE_CONNECTED, device.getAddress());
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device Name "
                                + device.getName());
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICE_NAME,
                                device.getName(), "device Name "
                                        + device.getName());
                    } else {
                        disconnect(device);
                    }
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.PBAPCM_ICD_CONNECTED_DEVICES_NULL);
            }

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "PBAP Profile connected devices : "
                            + mConnectedDeviceMap.size());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICE_LIST_SIZE,
                    mConnectedDeviceMap.size(), "PBAP Profile connected devices : "
                            + mConnectedDeviceMap.size());
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.PBAPCM_ICD_MBLUETOOTH_PROFILE_NULL);
        }

        TraceLog.exitLog();
        return connectedDevices;
    }

    /**
     * @brief Function used to get connected PBAP connection map
     * @return HashMap&lt;String, BluetoothDevice&gt; : Map of BluetoothDevices
     */
    public HashMap<String, BluetoothDevice> getPbapConnectionMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mConnectedDeviceMap;
    }

    /**
     * @brief Function used to get the profile proxy object of PBAP
     */
    private void getProfileProxy() {
        TraceLog.entryLog();
        final BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        PbapServiceConnection profileListener = new PbapServiceConnection();
        btAdapter.getProfileProxy(mContext, profileListener, DeviceServiceConstants.PROFILE_PBAP_CLIENT);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getProfileProxy() for PBAP called ");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_GET_PROFILE_PROXY_CALLED,
                "getProfileProxy", "getProfileProxy() for PBAP called ");
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to register PBAP events
     */
    private void registerReceiver() {
        TraceLog.entryLog();

        IntentFilter filter = new IntentFilter();
        filter.addAction(DeviceServiceConstants.PBAP_CONNECTION_STATE);
        filter.addAction(DeviceServiceConstants.PBAP_DOWNLOAD_STATE);
        filter.addAction(DeviceServiceConstants.PBAP_PB_SIZE_NOTIFICATION);
        mContext.registerReceiver(mPbapEventReceiver, filter);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle PBAP connection state changes
     */
    private void handlePbapConnectionStateChange(Intent intent) {
        TraceLog.entryLog();

        if (intent != null) {

            int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                    DeviceConstants.ConnectionState.DISCONNECTED);
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PBAP Connection status : "
                    + state);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PBAP_CONNECTION_STATUS,
                    state, "PBAP Connection status : "
                            + state);
            if (device != null) {

                switch (state) {
                    case DeviceConstants.ConnectionState.DISCONNECTED:
                    case DeviceConstants.ConnectionState.CONNECTED:
                        if (state == DeviceConstants.ConnectionState.DISCONNECTED) {
                            removeDeviceFromPbapMap(device.getAddress());
                        }
                        updateConnectedDeviceMap(state, device);
                        mDeviceConnectionStatus = state;
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_PBAP,
                                state, device.getAddress());
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                "PBAP connection state "
                                        + ": STATE_CONNECTING or STATE_DISCONNECTING");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PBAP_CONNECTION_STATE,
                                "PBAP connection state", "PBAP connection state "
                                        + ": STATE_CONNECTING or STATE_DISCONNECTING");
                        break;
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Bluetooth device is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.PBAPCM_HPCSC_BLUETOOTH_DEVICE_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for handling PBAP download state changes.
     * @param intent : Instance of Intent.
     */
    private void handlePbapDownloadStateChange(Intent intent) {
        TraceLog.entryLog();

        if (intent != null) {
            int downloadState = intent.getIntExtra(DeviceServiceConstants.PBAP_EXTRA_STATE,
                    DeviceConstants.DEFAULT_INITIALIZE_VALUE);
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Download_state_" + downloadState);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DOWNLOAD_STATE, downloadState,
                    "Download_state_" + downloadState);

            if (device != null) {
                switch (downloadState) {
                    case PbapDownloadState.PH_BOOK_DOWNLOAD_START:
                    case PbapDownloadState.PH_BOOK_DOWNLOAD_END:
                    case PbapDownloadState.MISSED_CALL_DOWNLOAD_START:
                    case PbapDownloadState.MISSED_CALL_DOWNLOAD_END:
                    case PbapDownloadState.INCOMING_CALL_DOWNLOAD_START:
                    case PbapDownloadState.INCOMING_CALL_DOWNLOAD_END:
                    case PbapDownloadState.OUTGOING_CALL_DOWNLOAD_START:
                    case PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END:
                        mDeviceConnectionListener.notifyDownloadStateChanged(device.getAddress(), downloadState);
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PBAPCM_INV_DL_STATE);
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_INVALID_DOWNLOAD_STATE,
                                PBAPCM_INV_DL_STATE,
                                PBAPCM_INV_DL_STATE);
                        break;
                }
            }
        }

        TraceLog.exitLog();

    }

    /**
     * @brief Method used for handling PBAP Phone Book Size Notification state changes.
     * @param intent : Instance of Intent.
     */
    public void handlePbapPhonebookSizeNotification(Intent intent) {
        TraceLog.entryLog();

        String phoneBookPath = intent.getStringExtra(BluetoothPbapClient.EXTRA_PHONEBOOK_PATH);
        int phoneBookSize = intent.getIntExtra(BluetoothPbapClient.EXTRA_DOWNLOAD_RESULT,
                DeviceConstants.DEFAULT_INITIALIZE_VALUE);
        BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " Phone-book path " + phoneBookPath
                + " Phone-book size " + phoneBookSize);
        sLogUtility.info(DeviceManagerServiceLogIds.PCM_HPS_NOTIFY_PB_SIZE_PATH,
                " Phone-book size " + phoneBookSize + " Phone-book Path " + phoneBookPath);

        if (device != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " Device address " + device.getAddress());
            sLogUtility.info(DeviceManagerServiceLogIds.PCM_HPS_NOTIFY_PB_SIZE_DEVICE_ID,
                    " Device address " + device.getAddress());

            mDeviceConnectionListener.notifyDownloadPhoneBookSize(device.getAddress(),
                    phoneBookPath, phoneBookSize);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, " Device getting null ");
            sLogUtility.warn(DeviceManagerServiceLogIds.PCM_HPS_NOTIFY_PB_SIZE_DEVICE_NULL);
        }

        TraceLog.exitLog();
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
        TraceLog.entryLog();
        boolean showStatus = false;
        if (deviceId == null) {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "checkPbapConnectionValidity deviceId null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_DEVICE_ID_NULL);
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_DEVICE, deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_MARKET_AREA, marketArea);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_CACHE, cacheStatus);
            // For EMEA market, first time once HFP is connected PBAP will be connected automatically
            // and download events will be triggered even before user's confirmation for downloading phonebook happen,
            // to handle that misbehaviour below mUserRequestedMapWithDevId is used.
            if (marketArea == DeviceServiceConstants.MARKET_TYPE_EMEA
                    && !cacheStatus) {
                // CACDF-56357 : Below snippet is to ensure that the events regarding phonebook/recent download
                // are triggered only after manual download data is triggered by the user.
                // If the map doesn't contains data for the particular device,
                // it means the events are triggered by platform even before user's trigger.
                if (mUserRequestedMapWithDevId.containsKey(deviceId)) {
                    Map<Integer, String> userRequestedPbapMap = mUserRequestedMapWithDevId.get(deviceId);
                    if (deviceId.equals(userRequestedPbapMap
                            .get(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START);
                    } else if (deviceId.equals(userRequestedPbapMap
                            .get(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(PbapDownloadState.PH_BOOK_DOWNLOAD_END);
                    } else if (deviceId.equals(userRequestedPbapMap
                            .get(PbapDownloadState.MISSED_CALL_DOWNLOAD_START))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(PbapDownloadState.MISSED_CALL_DOWNLOAD_START);
                    } else if (deviceId.equals(userRequestedPbapMap
                            .get(PbapDownloadState.MISSED_CALL_DOWNLOAD_END))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(PbapDownloadState.MISSED_CALL_DOWNLOAD_END);
                    } else if (deviceId.equals(userRequestedPbapMap
                            .get(PbapDownloadState.INCOMING_CALL_DOWNLOAD_START))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(PbapDownloadState.INCOMING_CALL_DOWNLOAD_START);
                    } else if (deviceId.equals(userRequestedPbapMap
                            .get(PbapDownloadState.INCOMING_CALL_DOWNLOAD_END))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(PbapDownloadState.INCOMING_CALL_DOWNLOAD_END);
                    } else if (deviceId.equals(userRequestedPbapMap
                            .get(PbapDownloadState.OUTGOING_CALL_DOWNLOAD_START))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(PbapDownloadState.OUTGOING_CALL_DOWNLOAD_START);
                    } else if (deviceId.equals(userRequestedPbapMap
                            .get(PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END))) {
                        showStatus = true;
                        userRequestedPbapMap.remove(PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END);
                    } else {
                        // do nothing
                    }
                    mUserRequestedMapWithDevId.put(deviceId, userRequestedPbapMap);
                } else {
                    // Do nothing, the events are fired by platform, without user trigger.
                    // Neglecting those, so returns false status.
                    sLogUtility.info(DeviceManagerServiceLogIds.DMS_PBAP_CONN_MGR_CHK_PBAP_CONN_INVALID);
                }
            } else {
                showStatus = true;
                if (mUserRequestedMapWithDevId.containsKey(deviceId)) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_DEV_ID_CLEARED, deviceId);
                    mUserRequestedMapWithDevId.remove(deviceId);
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "ShowPhonebookDownloadStatus " + showStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_CPM_PHONE_BOOK_DOWN_STATUS, showStatus);
        TraceLog.exitLog();
        return showStatus;
    }

    /**
     * @brief Method to update user requested connection map.
     *        set datas regarding download events, whenever user triggers phonebook download data.
     * @param deviceId : deviceId of the device requested.
     */
    public void setPbapUserConnetRequestMap(String deviceId) {
        TraceLog.entryLog();
        Map<Integer, String> userRequestedPbapMap = new HashMap<>();
        userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START, deviceId);
        userRequestedPbapMap.put(DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END, deviceId);
        userRequestedPbapMap.put(PbapDownloadState.MISSED_CALL_DOWNLOAD_START, deviceId);
        userRequestedPbapMap.put(PbapDownloadState.MISSED_CALL_DOWNLOAD_END, deviceId);
        userRequestedPbapMap.put(PbapDownloadState.INCOMING_CALL_DOWNLOAD_START, deviceId);
        userRequestedPbapMap.put(PbapDownloadState.INCOMING_CALL_DOWNLOAD_END, deviceId);
        userRequestedPbapMap.put(PbapDownloadState.OUTGOING_CALL_DOWNLOAD_START, deviceId);
        userRequestedPbapMap.put(PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END, deviceId);
        mUserRequestedMapWithDevId.put(deviceId, userRequestedPbapMap);
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_PBAP_CONN_MGR_REQ_MAP_SET, deviceId);
        TraceLog.exitLog();
    }


    /**
     * @brief Handler class to handle events from HfpEventReceiver
     */
    private static class PbapEventHandler extends Handler {
        /**
         * WeakReference for PbapConnectionManager instance
         */
        private final WeakReference<PbapConnectionManager> mPbapConnectionManager;

        /**
         * @brief Constructor
         * @param pbapConnectionManager : PbapConnectionManager instance
         */
        public PbapEventHandler(PbapConnectionManager pbapConnectionManager) {
            mPbapConnectionManager = new WeakReference<>(pbapConnectionManager);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param   msg Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PbapConnectionManager pbapConnectionManagerInstance = mPbapConnectionManager.get();

            if (pbapConnectionManagerInstance == null) {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "PbapConnectionManager instance is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.PBAPCM_HM_PBAP_CONNECTION_MANAGER_INSTANCE_NULL);
                return;
            }

            int type = msg.what;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_HANDLE_MESSAGE_TYPE, type,
                    "type = " + type);

            switch (type) {
                case DeviceServiceConstants.PBAP_CONNECTION_CHANGED: {
                    pbapConnectionManagerInstance.handlePbapConnectionStateChange((Intent) msg.obj);
                }
                break;

                case DeviceServiceConstants.PBAP_DOWNLOAD_CHANGED:
                    pbapConnectionManagerInstance.handlePbapDownloadStateChange((Intent) msg.obj);
                    break;

                case DeviceServiceConstants.PBAP_PHONEBOOK_SIZE_NOTIFICATION:
                    pbapConnectionManagerInstance.handlePbapPhonebookSizeNotification((Intent) msg.obj);
                    break;

                default:
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PBAPCM_UNHNDLD_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_UNHANDLE_MESSAGE_TYPE, PBAPCM_UNHNDLD_TYPE,
                            PBAPCM_UNHNDLD_TYPE);
                    break;
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief ServiceConnection class for PBAP profile
     */
    private class PbapServiceConnection implements BluetoothProfile.ServiceListener {

        /**
         * @brief Called to notify the client when the proxy object has been
         *          connected to the service.
         * @param   profile - FIELD_PBAP_CLIENT profile
         * @param   proxy   - proxy object
         */
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            TraceLog.entryLog();
            mPbapProfileProxy = proxy;
            mBluetoothProfile = proxy;
            initializeConnectedDeviceList();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PBAP Profile proxy obtained : "
                    + mPbapProfileProxy.toString());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PROFILE_PROXY_OBTAINED,
                    String.valueOf(mPbapProfileProxy),
                    "PBAP Profile proxy obtained : "
                            + mPbapProfileProxy.toString());
            mDeviceConnectionListener.onPbapProxyObtained();
            TraceLog.exitLog();
        }

        /**
         * @brief Called to notify the client that this proxy object has been
         *          disconnected from the service.
         * @param   profile - FIELD_PBAP_CLIENT profile
         */
        @Override
        public void onServiceDisconnected(int profile) {
            TraceLog.entryLog();
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "onServiceDisconnected");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SERVICE_DISCONNECTED,
                    "onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Receiver class used to handle PBAP profile events
     */
    private class PbapEventReceiver extends BroadcastReceiver {

        /**
         * @brief Constructor of PbapEventReceiver class
         */
        public PbapEventReceiver() {
            super();
        }

        /**
         * @brief Method receives PBAP events
         * @param context The Context in which the receiver is running.
         * @param intent  The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();

            if (context != null && intent != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : " + action);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_ACTION, action,
                        "Action : " + action);
                if (action != null) {
                    switch (action) {
                        case DeviceServiceConstants.PBAP_CONNECTION_STATE:
                            mPbapEventHandler.sendMessage(mPbapEventHandler
                                    .obtainMessage(DeviceServiceConstants.PBAP_CONNECTION_CHANGED, intent));
                            break;

                        case DeviceServiceConstants.PBAP_DOWNLOAD_STATE:
                            mPbapEventHandler.sendMessage(mPbapEventHandler
                                    .obtainMessage(DeviceServiceConstants.PBAP_DOWNLOAD_CHANGED, intent));
                            break;

                        case DeviceServiceConstants.PBAP_PB_SIZE_NOTIFICATION:
                            mPbapEventHandler.sendMessage(mPbapEventHandler
                                    .obtainMessage(DeviceServiceConstants.PBAP_PHONEBOOK_SIZE_NOTIFICATION, intent));
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PBAPCM_INV_VALUE);
                            sLogUtility.warn(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_INVALID_VALUE, PBAPCM_INV_VALUE,
                                    PBAPCM_INV_VALUE);
                            break;

                    }
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to remove device from PBAP connected Map.
     * @param address : device address
     */
    public void removeDeviceFromPbapMap(String address) {
        TraceLog.entryLog();
        if (!address.isEmpty() && mPbapConnectionMapTriggeredFromDm.contains(address)) {
            mPbapConnectionMapTriggeredFromDm.remove(address);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Device not removed from hfp map");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_IS_DEVICE_NOT_REMOVED_FROM_HFP_MAP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add device into PBAP connected Map.
     * @param address : device address
     */
    private void addDeviceFromPbapMap(String address) {
        TraceLog.entryLog();
        if (!address.isEmpty() && !mPbapConnectionMapTriggeredFromDm.contains(address)) {
            mPbapConnectionMapTriggeredFromDm.add(address);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Device not added to hfp map");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_IS_DEVICE_NOT_ADDED_TO_HFP_MAP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used check if the device is present in PBAP connected Map.
     * @param deviceId : device id of the device
     * @return boolean: status value used to check whether the device is present in PBAP map.
     *                   true if device present in map else return false.
     */
    public boolean isDevicePresentInPbapConnectedMap(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        if (deviceId != null && !deviceId.isEmpty()
                && mPbapConnectionMapTriggeredFromDm.contains(deviceId)) {
            status = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Status:" + status);
        TraceLog.exitLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_DEVICE_PRESENT_IN_HFP_MAP_STATUS, status);
        return status;
    }

    /**
     * @brief Function used to re-get the profile proxy object of PBAP
     */
    public void getProfileProxyWhenBtOn() {
        TraceLog.entryLog();
        if (mPbapProfileProxy != null) {
            getProfileProxy();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to close the profile proxy object of PBAP
     */
    public void closeProfileProxy() {
        TraceLog.entryLog();
        if (mPbapProfileProxy != null) {
            DeviceUtility.closeProfileProxy(mPbapProfileProxy, DeviceServiceConstants.PROFILE_PBAP_CLIENT);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }
}
