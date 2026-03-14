/**
 * @file        AvrcpConnectionManager.java
 * @brief       Class handles AVRCP connection functionality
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
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceUtility;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Class used to handle AVRCP connection functionality
 */
public class AvrcpConnectionManager {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Application context instance
     */
    private final Context mContext;
    /**
     * Receiver object for listening Avrcp events
     */
    private final AvrcpEventReceiver mAvrcpEventReceiver;
    /**
     * Handler instance to handle broadcast messages from PbapEventReceiver
     */
    private final AvrcpEventHandler mAvrcpEventHandler;
    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IProfileConnectionStatus mProfileConnectionListener;

    /**
     * HashMap to store Avrcp profile connected devices
     */
    private final HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
    /**
     * Instance to store Avrcp profile proxy object
     */
    private Object mAvrcpProfileProxy;
    /**
     * Instance of bluetooth profile
     */
    private BluetoothProfile mBluetoothProfile;

    /**
     * @brief Constructor
     * @param context : Application context instance
     * @param deviceConnectionListener : Listener object for transferring profile connection status
     */
    public AvrcpConnectionManager(Context context,
                                  IDeviceConnectionStatus deviceConnectionListener,
                                  IProfileConnectionStatus profileConnectionStatus) {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        mDeviceConnectionListener = deviceConnectionListener;
        mProfileConnectionListener = profileConnectionStatus;
        mAvrcpEventReceiver = new AvrcpConnectionManager.AvrcpEventReceiver();
        mAvrcpEventHandler = new AvrcpConnectionManager.AvrcpEventHandler(this);
        getProfileProxy();
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get AvrcpProfileProxy object
     * @return Object : AvrcpProfileProxy object
     */
    @Nullable
    public Object getAvrcpProfileProxy() {
        return mAvrcpProfileProxy;
    }

    /**
     * @brief Function used to connect AVRCP profile
     * @param device : Bluetooth device object, which needs to be connected
     */
    public void connect(@Nullable BluetoothDevice device) {
        TraceLog.entryLog();
        new Thread(() -> {
            if (mAvrcpProfileProxy != null && device != null) {
                try {
                    mAvrcpProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_CONNECT,
                            BluetoothDevice.class).invoke(mAvrcpProfileProxy, device);
                } catch (IllegalAccessException | InvocationTargetException
                        | NoSuchMethodException exception) {
                    TraceLog.exceptionLog("Exception in AVRCP profile connect()", exception);
                    sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_AVRCP_PROFILE_CONNECT_EXCEPTION,
                            exception.getMessage(),
                            "Exception in AVRCP profile connect()" + exception.getMessage());
                }
            }
        }).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disconnect the AVRCP Profile
     * @param device : Bluetooth device object, which needs to be disconnected
     */
    public void disconnect(@Nullable BluetoothDevice device) {
        TraceLog.entryLog();
        new Thread(() -> {
            if (mAvrcpProfileProxy != null && device != null) {
                try {
                    mAvrcpProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_DISCONNECT,
                            BluetoothDevice.class).invoke(mAvrcpProfileProxy, device);
                } catch (IllegalAccessException | InvocationTargetException
                        | NoSuchMethodException exception) {
                    TraceLog.exceptionLog("Exception in AVRCP profile disconnect()", exception);
                    sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_AVRCP_PROFILE_DISCONNECT_EXCEPTION,
                            exception.getMessage(),
                            "Exception in AVRCP profile disconnect()" + exception.getMessage());
                }
            }
        }).start();
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to get connectHed AVRCP device list
     * @return List&lt;BluetoothDevice&gt; : list of BluetoothDevices
     */
    public List<BluetoothDevice> getConnectedDeviceList() {
        TraceLog.entryLog();
        List<BluetoothDevice> deviceList = new ArrayList<>(mConnectedDeviceMap.values());
        if (deviceList.size() > DeviceServiceConstants.DEVICE_COUNT_ONE) {
            deviceList = mDeviceConnectionListener.getSortedConnectedDeviceList(deviceList);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    " AVRCP device list have only connected device");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_DEVICE_ONLY_HAVING_CONNECTED_DEVICE);
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Function used to check and update the current Avrcp status from
     *        BluetoothAvrcpClient service.
     */
    public void updateAvrcpProfilesCurrentStatus() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices;
        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();

            if (connectedDevices != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevices : " + connectedDevices);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE,
                        connectedDevices.size(),
                        "Device connectedDevices.size() : " + connectedDevices.size());
                List<BluetoothDevice> connectedDevicesListFromMap = getConnectedDeviceList();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevicesListFromMap : " + connectedDevicesListFromMap);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP,
                        connectedDevicesListFromMap.size(),
                        "Device connectedDevices.size() : "
                                + connectedDevicesListFromMap.size());
                if (connectedDevices.isEmpty() && !connectedDevicesListFromMap.isEmpty()) {
                    for (BluetoothDevice device : connectedDevicesListFromMap) {
                        updateConnectedDeviceMap(DeviceConstants.ConnectionState.DISCONNECTED, device);
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_AVRCP,
                                DeviceConstants.ConnectionState.DISCONNECTED, device.getAddress());
                    }
                } else {
                    // Do nothing
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.ACM_UAPCS_CONNECTED_DEVICES_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.ACM_UAPCS_MBLUETOOTH_PROFILE_NULL);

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
     * @brief Function used to get connected Avrcp connection map
     * @return HashMap&lt;String, BluetoothDevice&gt; : Map of BluetoothDevices
     */
    public Map<String, BluetoothDevice> getAvrcpConnectionMap() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.AVRCP_CONNECTED_MAP_DEVICE_IDS,
                this.mConnectedDeviceMap.keySet().toString());
        TraceLog.exitLog();
        return mConnectedDeviceMap;
    }


    /**
     * @brief Function used to get the profile proxy object of Avrcp
     */
    private void getProfileProxy() {
        TraceLog.entryLog();
        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        AvrcpServiceConnection profileListener = new AvrcpServiceConnection();
        btAdapter.getProfileProxy(mContext, profileListener, DeviceServiceConstants.PROFILE_AVRCP_CLIENT);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getProfileProxy() for Avrcp called ");
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_GET_PROFILE_PROXY_FOR_AVRCP_CALLED);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to register Avrcp events
     */
    private void registerReceiver() {
        TraceLog.entryLog();

        IntentFilter filter = new IntentFilter();
        filter.addAction(DeviceServiceConstants.AVRCP_CONNECTION_STATE_CHANGED);
        mContext.registerReceiver(mAvrcpEventReceiver, filter);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle Avrcp state connection changes
     */
    private void handleAvrcpConnectionStateChange(Intent intent) {
        TraceLog.entryLog();

        int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED);
        BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Avrcp Connection status : " + state);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_CONNECTION_STATUS,
                state);
        if (device != null) {
            switch (state) {
                case DeviceConstants.ConnectionState.CONNECTED:
                case DeviceConstants.ConnectionState.DISCONNECTED:
                case DeviceConstants.ConnectionState.CONNECTING:
                case DeviceConstants.ConnectionState.DISCONNECTING:
                    updateConnectedDeviceMap(state, device);
                    mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_AVRCP,
                            state, device.getAddress());
                    break;
                default:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Unhandled Avrcp connection state : " + state);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_UNHANDLED_AVRCP_CONNECTION_STATE,
                            state);
                    break;
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to updated Avrcp profile connected device list
     *        based on its connection state
     * @param state : Current connection state of Avrcp profile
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
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device : Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.ACM_UCDM_DEVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the Avrcp connected BluetoothDevice list from BT stack
     */
    public void initializeConnectedDeviceList() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices;

        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();
            if (connectedDevices != null && !connectedDevices.isEmpty()) {
                for (BluetoothDevice device : connectedDevices) {
                    if (mDeviceConnectionListener.isDeviceProfileEnabled(device.getAddress(),
                            DeviceConstants.PROFILE_A2DP)
                            && !mDeviceConnectionListener.isChargeOnlyModeEnabled(device.getAddress())) {
                        mConnectedDeviceMap.put(device.getAddress(), device);
                        mProfileConnectionListener
                                .onProfileStatusChanged(DeviceConstants.PROFILE_AVRCP,
                                        BluetoothProfile.STATE_CONNECTED, device.getAddress());
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device Name "
                                + device.getName());
                        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_DEVICE_NAME,
                                device.getName());
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "Disconnect AVRCP");
                        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_DISCONNECT,
                                device.getName());
                        //disconnect(device);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDevices is null/empty");
                sLogUtility.warn(DeviceManagerServiceLogIds.ACM_ICDL_CONNECTED_DEVICES_NULL_OR_EMPTY);
            }

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Avrcp Profile connected devices : " + mConnectedDeviceMap.size());
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_PROFILE_CONNECTED_DEVICES,
                    mConnectedDeviceMap.size());
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.ACM_ICDL_MBLUETOOTH_PROFILE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from AvrcpEventReceiver
     */
    private static class AvrcpEventHandler extends Handler {
        /**
         * WeakReference for AvrcpConnectionManager instance
         */
        private final WeakReference<AvrcpConnectionManager> mAvrcpConnectionManager;

        /**
         * @brief Constructor
         * @param avrcpConnectionManager : AvrcpConnectionManager instance
         */
        public AvrcpEventHandler(AvrcpConnectionManager avrcpConnectionManager) {
            mAvrcpConnectionManager = new WeakReference<>(avrcpConnectionManager);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();

            AvrcpConnectionManager avrcpConnectionManagerInstance = mAvrcpConnectionManager.get();

            if (avrcpConnectionManagerInstance == null) {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "AvrcpConnectionManagerInstance instance is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.ACM_HM_AVRCP_CMI_INSTANCE_NULL);
                return;
            }

            int type = msg.what;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_MESSAGE_TYPE,
                    type);
            if (type == DeviceServiceConstants.AVRCP_CONNECTION_CHANGED) {
                avrcpConnectionManagerInstance
                        .handleAvrcpConnectionStateChange((Intent) msg.obj);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled type");
                sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_UNHANDLED_MESSAGE_TYPE);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief ServiceConnection class for Avrcp profile
     */
    private class AvrcpServiceConnection implements BluetoothProfile.ServiceListener {

        /**
         * @brief Called to notify the client when the proxy object has been
         *        connected to the service.
         * @param profile : FIELD_HEADSET_CLIENT profile
         * @param proxy : proxy object
         */
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            TraceLog.entryLog();
            mAvrcpProfileProxy = proxy;
            mBluetoothProfile = proxy;
            initializeConnectedDeviceList();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Avrcp Profile proxy obtained : "
                    + mAvrcpProfileProxy.toString());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_AVRCP_PROFILE_PROXY_OBTAINED, mAvrcpProfileProxy.toString());
            TraceLog.exitLog();
        }

        /**
         * @brief Called to notify the client that this proxy object has been
         *        disconnected from the service.
         * @param profile : FIELD_HEADSET_CLIENT profile
         */
        @Override
        public void onServiceDisconnected(int profile) {
            TraceLog.entryLog();
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "onServiceDisconnected");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_SERVICE_DISCONNECTED,
                    "onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Receiver class used to handle Avrcp profile events
     */
    private class AvrcpEventReceiver extends BroadcastReceiver {

        /**
         * @brief Constructor of AvrcpEventReceiver class
         */
        public AvrcpEventReceiver() {
            super();
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method receives Avrcp events
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (context != null && intent != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : " + action);
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_DEVICE_ACTION, action);
                if (action != null) {
                    if (action.equals(DeviceServiceConstants.AVRCP_CONNECTION_STATE_CHANGED)) {
                        mAvrcpEventHandler.sendMessage(mAvrcpEventHandler
                                .obtainMessage(DeviceServiceConstants
                                        .AVRCP_CONNECTION_CHANGED, intent));
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Unhandled Event");
                        sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_UNHANDLED_EVENT);
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : Null");
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_RECIEVER_CONTEXT,
                        "Context is null");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to re-get the profile proxy object of Avrcp
     */
    public void getProfileProxyWhenBtOn() {
        TraceLog.entryLog();
        if (mAvrcpProfileProxy != null) {
            getProfileProxy();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to close the profile proxy object of Avrcp
     */
    public void closeProfileProxy() {
        TraceLog.entryLog();
        if (mAvrcpProfileProxy != null) {
            DeviceUtility.closeProfileProxy(mAvrcpProfileProxy, DeviceServiceConstants.PROFILE_AVRCP_CLIENT);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }
}
