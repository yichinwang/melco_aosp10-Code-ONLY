/**
 * @file        A2dpConnectionManager.java
 * @brief       Class handles A2DP connection functionality
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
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
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.SoftReference;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @brief Class used to handle A2DP connection functionality
 */
public class A2dpConnectionManager {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Application context instance
     */
    private final Context mContext;
    /**
     * Receiver object for listening A2DP events
     */
    private final A2dpEventReceiver mA2dpEventReceiver;
    /**
     * Handler instance to handle broadcast messages from PbapEventReceiver
     */
    private final A2dpEventHandler mA2dpEventHandler;
    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IProfileConnectionStatus mProfileConnectionListener;
    /**
     * HashMap to store A2DP profile connected devices
     */
    private final HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
    /**
     * HashSet used to save devices in which A2DP force disconnect called. Remove after device got disconnected
     */
    private Set<String> mForceDisconnectA2dpDeviceSet = new HashSet<>();
    /**
     * Instance to store A2DP profile proxy object
     */
    private Object mA2dpProfileProxy;
    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Instance of bluetooth profile
     */
    private BluetoothProfile mBluetoothProfile;

    /**
     * @brief Used for background processing for a2dp connection change.
     */
    public class NotifyRunnable implements Runnable {

        /**
         * Variable to denote current mDeviceId.
         */
        private String mDeviceId;

        /**
         * @brief Constructor for the NotifyRunnable.
         */
        public NotifyRunnable(String deviceId) {
            mDeviceId = deviceId;
        }

        /**
         * @brief Used for notify A2dp connect triggered.
         */
        @Override
        public void run() {

            if (mDeviceConnectionListener != null && mDeviceId != null) {
                mDeviceConnectionListener.notifyA2dpConnectionCalled(mDeviceId);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceConnectionListener "
                        + "null");
                sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_RUN_MDEVICE_CONNECTION_LISTENER_NULL);
            }
        }
    }

    /**
     * @brief Constructor
     * @param context : Application context instance
     * @param deviceConnectionListener : Listener object for transferring profile connection status
     */
    public A2dpConnectionManager(Context context, IDeviceConnectionStatus deviceConnectionListener,
                                 IProfileConnectionStatus profileConnectionStatus) {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        mDeviceConnectionListener = deviceConnectionListener;
        mProfileConnectionListener = profileConnectionStatus;
        mA2dpEventReceiver = new A2dpEventReceiver();
        mA2dpEventHandler = new A2dpEventHandler(this);
        getProfileProxy();
        registerReceiver();

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get connected A2dp device list
     * @return List&lt;BluetoothDevice&gt; : list of BluetoothDevices
     */
    public List<BluetoothDevice> getConnectedDeviceList() {
        TraceLog.entryLog();
        List<BluetoothDevice> deviceList = new ArrayList<>(mConnectedDeviceMap.values());
        if (deviceList.size() > DeviceServiceConstants.DEVICE_COUNT_ONE) {
            deviceList = mDeviceConnectionListener.getSortedConnectedDeviceList(deviceList);
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_DEVICE_LIST_HAVE_ONLY_CONNECTED_DEVICE);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    " A2DP device list have only connected device");
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Function used to check and update the current A2dp status from
     *        BluetoothA2dpClient service.
     */
    public void updateA2dpProfilesCurrentStatus() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices;
        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();
            if (connectedDevices != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevices : " + connectedDevices);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE,
                        connectedDevices.size(),
                        "Device connectedDevices.size() : " + connectedDevices.size());

                List<BluetoothDevice> connectedDevicesListFromMap = getConnectedDeviceList();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevicesListFromMap : " + connectedDevicesListFromMap);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP,
                        connectedDevicesListFromMap.size(),
                        "Device connectedDevices.size() : "
                                + connectedDevicesListFromMap.size());
                if (connectedDevices.isEmpty() && !connectedDevicesListFromMap.isEmpty()) {
                    for (BluetoothDevice device : connectedDevicesListFromMap) {
                        updateConnectedDeviceMap(DeviceConstants.ConnectionState.DISCONNECTED, device);
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_A2DP,
                                DeviceConstants.ConnectionState.DISCONNECTED, device.getAddress());
                    }
                } else {
                    // Do nothing
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDevices is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_UA2PCS_CONNECTED_DEVICES_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_UA2PCS_MBLUETOOTH_PROFILE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove a device from connected device map
     * @param bluetoothDevice : Bluetooth device instance
     */
    public void removeDeviceFromMap(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "removeDeviceFromMap : " + bluetoothDevice.getAddress());
        sLogUtility.info(DeviceManagerServiceLogIds.A2DP_CONN_MGR_REMOVE_DEVICE);
        sLogUtility.info(DeviceManagerServiceLogIds.A2DP_CONN_MGR_REMOVE_DEV_BT_ADDRESS, bluetoothDevice.getAddress());
        mConnectedDeviceMap.remove(bluetoothDevice.getAddress());
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get connected A2DP connection map
     * @return HashMap&lt;String, BluetoothDevice&gt; : Map of BluetoothDevices
     */
    public Map<String, BluetoothDevice> getA2dpConnectionMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        sLogUtility.info(DeviceManagerServiceLogIds.A2DP_CONNECTED_MAP_DEVICE_IDS,
                this.mConnectedDeviceMap.keySet().toString());
        return  this.mConnectedDeviceMap;
    }

    /**
     * @brief Function used to connect A2DP profile
     * @param device : Bluetooth device object, which needs to be connected
     */
    public void connect(BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            new Thread(() -> {
                if (mA2dpProfileProxy != null && device != null) {
                    try {
                        sLogUtility.info(DeviceManagerServiceLogIds.A2DP_CM_CONNECT, device.getAddress());
                        mA2dpProfileProxy.getClass().getMethod(DeviceServiceConstants
                                .METHOD_CONNECT, BluetoothDevice.class).invoke(mA2dpProfileProxy,
                                device);

                    } catch (IllegalAccessException | InvocationTargetException
                            | NoSuchMethodException e) {
                        sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_EXCEPTION_IN_A2DP_PROFILE_CONNECT, e.getMessage(),
                                "Exception in A2dp profile connect()" + e.getMessage());
                        TraceLog.exceptionLog("Exception in A2dp profile connect()", e);
                    }
                }
            }).start();

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connect(), device null");
            sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_CONNECT_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disconnect A2dp profile
     * @param device : Bluetooth device object, which needs to be disconnected
     */
    public void disconnect(BluetoothDevice device) {
        TraceLog.entryLog();
        new Thread(() -> {

            if (mA2dpProfileProxy != null && device != null) {
                try {
                    sLogUtility.info(DeviceManagerServiceLogIds.A2DP_CM_DISCONNECT, device.getAddress());
                    mA2dpProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_DISCONNECT,
                            BluetoothDevice.class).invoke(mA2dpProfileProxy, device);
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    sLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_EXCEPTION_IN_A2DP_PROFILE_DISCONNECT,
                            e.getMessage(),
                            "Exception in A2dp profile disconnect()" + e.getMessage());
                    TraceLog.exceptionLog("Exception in A2dp profile disconnect()", e);
                }
            }
        }).start();

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the profile proxy object of A2dp
     */
    private void getProfileProxy() {
        TraceLog.entryLog();

        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        A2dpServiceConnection profileListener = new A2dpServiceConnection();
        btAdapter.getProfileProxy(mContext, profileListener, DeviceServiceConstants.PROFILE_A2DP_CLIENT);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getProfileProxy() for A2DP called ");
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_GET_PROFILE_PROXY_FOR_A2DP_CALLED);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to register A2dp events
     */
    private void registerReceiver() {
        TraceLog.entryLog();

        IntentFilter filter = new IntentFilter();
        filter.addAction(DeviceServiceConstants.A2DP_CONNECTION_STATE_CHANGED);
        mContext.registerReceiver(mA2dpEventReceiver, filter);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle A2dp state connection changes
     */
    private void handleA2dpConnectionStateChange(Intent intent) {
        TraceLog.entryLog();

        int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED);
        BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "A2DP Connection status : " + state);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_A2DP_CONNECTION_STATUS, state,
                "A2DP Connection status : " + state);
        if (device != null) {
            String deviceId = device.getAddress();
            switch (state) {
                case DeviceConstants.ConnectionState.CONNECTED:
                case DeviceConstants.ConnectionState.CONNECTING:
                    updateConnectedDeviceMap(state, device);
                    boolean disconnectStatus = checkAndDisconnectA2dp(deviceId);
                    if (!disconnectStatus) {
                        if (state == DeviceConstants.ConnectionState.CONNECTED) {
                            NotifyRunnable notifyA2dpRunnable = new NotifyRunnable(deviceId);
                            if (mHandler != null) {
                                //For removing callbacks if any.
                                mHandler.removeCallbacksAndMessages(null);
                                mHandler.postDelayed(notifyA2dpRunnable, DeviceServiceConstants
                                        .CONST_TIMEOUT_A2DP_CONNECTION);
                            }
                        }
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_A2DP,
                                state, device.getAddress());
                    }
                    break;

                case DeviceConstants.ConnectionState.DISCONNECTED:
                    if (mForceDisconnectA2dpDeviceSet.contains(deviceId)) {
                        mForceDisconnectA2dpDeviceSet.remove(deviceId);
                    }
                    updateConnectedDeviceMap(state, device);
                    mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_A2DP,
                            state, device.getAddress());
                    break;
                case DeviceConstants.ConnectionState.DISCONNECTING:
                    updateConnectedDeviceMap(state, device);
                    if (!mForceDisconnectA2dpDeviceSet.contains(deviceId)) {
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_A2DP,
                                state, device.getAddress());
                    }
                    break;
                default:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Unhandled A2DP connection state : " + state);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_UNHANDLED_A2DP_CONNECTION_STATE, state,
                            "Unhandled A2DP connection state : " + state);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_HA2CSC_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check A2DP disconnect status and force disconnect.
     * @param deviceId : represents the device.
     * @return return true, if A2DP connection needs to be disconnected.
     */
    private boolean checkAndDisconnectA2dp(String deviceId) {
        boolean disconnectStatus = false;
        String requestMapEntry =
                mDeviceConnectionListener.getContainsConnectionRequestKey(
                        DeviceConstants.PROFILE_A2DP, deviceId);
        if ((requestMapEntry == null
                && !mDeviceConnectionListener.isProjectionActive(deviceId)
                && !mDeviceConnectionListener.isAnyProjectionRequestOngoingForDevice(deviceId)
                && checkInvalidOrMaxLimitReached(deviceId))
                || mDeviceConnectionListener.getIsECallInProgress()) {
            mForceDisconnectA2dpDeviceSet.add(deviceId);
            mDeviceConnectionListener.forceDisconnectProfile(deviceId, DeviceServiceConstants
                    .PROFILE_TYPE_A2DP);
            disconnectStatus = true;
        }
        sLogUtility.info(
                DeviceManagerServiceLogIds.DEV_MGR_SRV_HANDLE_A2DP_CONNECTION_DISCONNECTION_STATUS,
                disconnectStatus);
        return disconnectStatus;
    }

    /**
     * @brief Method to check whether max Btsa limit is reached or connection is invalid.
     * @param deviceId : represents the device.
     * @return return true, if invalid connection or max devices connected.
     */
    private boolean checkInvalidOrMaxLimitReached(String deviceId) {
        return (mDeviceConnectionListener.isMaximumBtsaConnected()
                || !mDeviceConnectionListener.isEnabledAndValidConnection(deviceId, DeviceConstants.PROFILE_A2DP));
    }

    /**
     * @brief Function used to updated A2dp profile connected device list
     *        based on its connection state
     * @param state : Current connection state of A2dp profile
     * @param device : Bluetooth device object
     */
    private void updateConnectedDeviceMap(int state, BluetoothDevice device) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "updateConnectedDeviceMap : " + state);
        sLogUtility.info(DeviceManagerServiceLogIds.A2DP_CONN_MGR_UPDATE_CONNECTED_DEVICE_MAP);
        sLogUtility.info(DeviceManagerServiceLogIds.A2DP_CONN_MGR_UPDATE_CONNECTED_DEVICE_MAP_CONN_STATE, state);
        if (device != null) {
            if (state == DeviceConstants.ConnectionState.CONNECTED) {
                mConnectedDeviceMap.put(device.getAddress(), device);
            } else {
                mConnectedDeviceMap.remove(device.getAddress());
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "device : Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_UCDM_DEVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the A2dp connected BluetoothDevice list from BT stack
     */
    public void initializeConnectedDeviceList() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices;

        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();
            if (connectedDevices != null && !connectedDevices.isEmpty()) {
                for (BluetoothDevice device : connectedDevices) {
                    if (mDeviceConnectionListener != null) {
                        if (mDeviceConnectionListener.isDeviceProfileEnabled(device.getAddress(),
                                DeviceConstants.PROFILE_A2DP)
                                && !mDeviceConnectionListener.isChargeOnlyModeEnabled(device.getAddress())) {
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "initializeConnectedDeviceList : " + device.getAddress());
                            mConnectedDeviceMap.put(device.getAddress(), device);
                            mProfileConnectionListener
                                    .onProfileStatusChanged(DeviceConstants.PROFILE_A2DP,
                                            BluetoothProfile.STATE_CONNECTED, device.getAddress());
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device Name "
                                    + device.getName());
                            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_TO_GET_A2DP_CONNECTED_DEVICE,
                                    device.getName());
                        } else {
                            disconnect(device);
                        }
                    } else {
                        sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_ICDL_MDEVICE_CONNECTION_LISTENER_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDevices is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_ICDL_CONNECTED_DEVICES_NULL);
            }

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "A2dp Profile connected devices : "
                            + mConnectedDeviceMap.size());
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_LIST_OF_A2DP_CONNECTED_DEVICES,
                    mConnectedDeviceMap.size());
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_ICDL_MBLUETOOTH_PROFILE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from A2dpEventReceiver
     */
    private static class A2dpEventHandler extends Handler {
        /**
         * SoftReference for A2dpConnectionManager instance
         */
        private final SoftReference<A2dpConnectionManager> mA2dpConnectionManager;

        /**
         * @brief Constructor
         * @param a2dpConnectionManager : A2dpConnectionManager instance
         */
        public A2dpEventHandler(A2dpConnectionManager a2dpConnectionManager) {
            mA2dpConnectionManager = new SoftReference<>(a2dpConnectionManager);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();

            A2dpConnectionManager a2dpConnectionManagerInstance = mA2dpConnectionManager.get();

            if (a2dpConnectionManagerInstance == null) {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "a2dpConnectionManagerInstance instance is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_HM_A2DP_CONNECTION_MNGR_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_MESSAGE_TYPE, type);
            if (type == DeviceServiceConstants.A2DP_CONNECTION_CHANGED) {
                a2dpConnectionManagerInstance.handleA2dpConnectionStateChange((Intent) msg.obj);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled type");
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_MESSAGE_UNHANDLED_TYPE, "Unhandled type");
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief ServiceConnection class for A2dp profile
     */
    private class A2dpServiceConnection implements BluetoothProfile.ServiceListener {

        /**
         * @brief Called to notify the client when the proxy object has been
         *        connected to the service.
         * @param profile : FILED_A2DP_CLIENT profile
         * @param proxy : proxy object
         */
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profile : " + profile);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_FILED_A2DP_CLIENT_PROFILE, profile);
            mA2dpProfileProxy = proxy;
            mBluetoothProfile = proxy;
            initializeConnectedDeviceList();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "A2dp Profile proxy obtained : "
                    + mA2dpProfileProxy.toString());
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_PROFILE_PROXY_OBTAINED);
            mDeviceConnectionListener.onA2dpProxyObtained();
            TraceLog.exitLog();
        }

        /**
         * @brief Called to notify the client that this proxy object has been
         *        disconnected from the service.
         * @param profile : FILED_A2DP_CLIENT profile
         */
        @Override
        public void onServiceDisconnected(int profile) {
            TraceLog.entryLog();
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "onServiceDisconnected");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_SERVICE_DISCONNECTED,
                    "onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Receiver class used to handle A2dp profile events
     */
    private class A2dpEventReceiver extends BroadcastReceiver {

        /**
         * @brief Constructor of A2dpEventReceiver class
         */
        public A2dpEventReceiver() {
            super();
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method receives A2dp events
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (context != null && intent != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : " + action);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_DEVICE_ACTION, action);
                if (action != null) {
                    if (action.equals(DeviceServiceConstants.A2DP_CONNECTION_STATE_CHANGED)) {
                        mA2dpEventHandler.sendMessage(mA2dpEventHandler
                                .obtainMessage(DeviceServiceConstants
                                        .A2DP_CONNECTION_CHANGED, intent));
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled Event");
                        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_UNHANDLED_EVENT);
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : Null");
                    sLogUtility.warn(DeviceManagerServiceLogIds.A2DCM_OR_EVENT_ACTION_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Context : " + context
                        + "Intent :" + intent);
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_RECIEVER_CONTEXT);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to re-get the profile proxy object of A2dp
     */
    public void getProfileProxyWhenBtOn() {
        TraceLog.entryLog();
        if (mA2dpProfileProxy != null) {
            getProfileProxy();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to close the profile proxy object of A2dp
     */
    public void closeProfileProxy() {
        TraceLog.entryLog();
        if (mA2dpProfileProxy != null) {
            DeviceUtility.closeProfileProxy(mA2dpProfileProxy, DeviceServiceConstants.PROFILE_A2DP_CLIENT);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }
}
